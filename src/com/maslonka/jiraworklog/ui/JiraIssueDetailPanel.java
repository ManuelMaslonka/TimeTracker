package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;
import com.intellij.ui.table.JBTable;
import com.intellij.ide.BrowserUtil;
import com.intellij.ui.JBColor;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.JBFont;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.BadLocationException;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.datatransfer.StringSelection;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.awt.Graphics;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssueDetailPanel extends IssueSurface {
    private static final String DESCRIPTION_LABEL = "issue.detail.description";
    private static final String LOG_TIME_LABEL = "log.time.label";
    private static final String COMMENTS_LABEL = "issue.detail.comments";
    private static final String DISABLE_HTML = "html.disable";
    private static final String MUTED_FOREGROUND = "Label.infoForeground";
    private final transient Project project;
    private final transient Runnable refreshLists;
    private final transient Runnable refreshTimesheet;
    private final List<Integer> commentSeparators = new ArrayList<>();
    private JButton commentAction;
    private transient List<IssueReference> epicChildren;
    private final transient java.util.Deque<Navigation> history = new java.util.ArrayDeque<>();
    private transient Navigation current;
    private int restoreCaret;
    private transient List<IssueWorklog> worklogs;
    private final JTabbedPane activity = new JTabbedPane();
    private final JButton summaryLog = new JButton(text(LOG_TIME_LABEL));
    private final JButton editEstimates = new JButton(text("issue.estimate.edit"));
    private final IssueTimeSummary timeSummary = new IssueTimeSummary(summaryLog, editEstimates);
    private static final int DESCRIPTION_TAB = 0;
    private static final int COMMENTS_TAB = 1;
    private static final int WORKLOG_TAB = 2;
    private int activityIndex;
    private boolean scrollToComments;
    private final JTextArea title = area();
    private final JTextPane document = new JTextPane();
    private final JTextPane comments = new JTextPane() {
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(JBColor.border());
            for (int offset : commentSeparators) {
                try {
                    var position = modelToView2D(offset);
                    if (position != null) {
                        int y = (int) position.getCenterY();
                        graphics.drawLine(getInsets().left, y, getWidth() - getInsets().right - 1, y);
                    }
                } catch (BadLocationException ex) {
                    throw new IllegalStateException(ex);
                }
            }
        }
    };
    private final JBLabel keyLabel = new JBLabel();
    private final JBLabel metadata = new JBLabel();
    private final JBLabel statusLabel = new JBLabel();
    private final JBLabel notice = new JBLabel();
    private final JButton browse = new JButton(text("dashboard.open"));
    private final JButton log = new JButton(text(LOG_TIME_LABEL));
    private final JButton copy = new JButton(text("issue.detail.copy"));
    private final JButton assign = new JButton(text("issue.detail.assign"));
    private final JButton status = new JButton(text("dashboard.change.status"));
    private final JButton returnToTimesheet = new JButton(text("issue.detail.back.to.timesheet"));
    private final JButton close = new JButton("×");
    private final JButton back = new JButton("‹ " + text("issue.connections.back"));
    private record Navigation(String site, DashboardIssue issue, int caret) {}
    private record LoadedIssue(IssueDetails issue, List<IssueWorklog> entries, List<IssueReference> children) {}
    private transient SwingWorker<LoadedIssue, Void> pending;
    private transient IssueDetails loaded;

    JiraIssueDetailPanel(Project project, Runnable refreshLists, Runnable refreshTimesheet) {
        super(new BorderLayout());
        this.project = project;
        this.refreshLists = refreshLists;
        this.refreshTimesheet = refreshTimesheet;
        setBorder(JBUI.Borders.empty(12, 16));
        title.setOpaque(false);
        title.setFont(JBFont.h1().asBold());
        title.setBorder(JBUI.Borders.empty(4, 0));
        keyLabel.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        metadata.putClientProperty(DISABLE_HTML, true);
        metadata.setForeground(JBColor.namedColor(MUTED_FOREGROUND, JBColor.GRAY));
        close.setToolTipText(text("issue.detail.close"));
        close.getAccessibleContext().setAccessibleName(text("issue.detail.close"));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel eyebrow = new JPanel(new BorderLayout());
        eyebrow.setOpaque(false);
        var navigation = new JPanel(new CommandRow());
        navigation.setOpaque(false);
        back.setVisible(false);
        back.addActionListener(_ -> {
            if (!history.isEmpty()) {
                var previous = history.pop();
                loadIssue(previous.site(), previous.issue());
                restoreCaret = previous.caret();
            }
        });
        returnToTimesheet.setVisible(false);
        navigation.add(returnToTimesheet);
        navigation.add(back);
        navigation.add(keyLabel);
        eyebrow.add(navigation, BorderLayout.CENTER);
        eyebrow.add(close, BorderLayout.EAST);
        header.add(eyebrow, BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        var issueMeta = new JPanel(new CommandRow());
        issueMeta.setOpaque(false);
        statusLabel.putClientProperty(DISABLE_HTML, true);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
        issueMeta.add(statusLabel);
        issueMeta.add(status);
        issueMeta.add(metadata);
        issueMeta.add(assign);
        header.add(issueMeta, BorderLayout.SOUTH);
        var overview = new JPanel(new BorderLayout());
        overview.setOpaque(false);
        overview.add(header, BorderLayout.NORTH);
        overview.add(timeSummary, BorderLayout.CENTER);
        add(overview, BorderLayout.NORTH);

        document.getAccessibleContext().setAccessibleName(text("issue.detail.details"));
        comments.getAccessibleContext().setAccessibleName(text(COMMENTS_LABEL));
        activity.addTab(text(DESCRIPTION_LABEL), textScroll(document));
        add(activity, BorderLayout.CENTER);

        JPanel actions = new JPanel(new CommandRow());
        actions.setOpaque(false);
        for (var button : new JButton[]{copy, browse}) actions.add(button);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(actions, BorderLayout.CENTER);
        notice.setBorder(JBUI.Borders.empty(0, 4, 2, 4));
        footer.add(notice, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        copy.addActionListener(_ -> {
            if (loaded != null) {
                CopyPasteManager.getInstance().setContents(new StringSelection(copyText(loaded)));
                notice.setText(text("issue.detail.copied"));
            }
        });
    }

    private static JBScrollPane textScroll(JTextPane pane) {
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.setFont(JBFont.regular().deriveFont(Font.PLAIN));
        pane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        pane.setBorder(JBUI.Borders.empty(8));
        var scroll = new JBScrollPane(pane);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    void onClose(Runnable action) {
        close.addActionListener(_ -> {
            if (pending != null) pending.cancel(true);
            loaded = null;
            current = null;
            history.clear();
            returnToTimesheet.setVisible(false);
            action.run();
        });
    }

    void open(String site, DashboardIssue issue) {
        returnToTimesheet.setVisible(false);
        history.clear();
        loadIssue(site, issue);
    }

    void onReturnToTimesheet(Runnable action) {
        replaceAction(returnToTimesheet, action);
        returnToTimesheet.setVisible(true);
    }

    private void navigate(IssueReference reference) {
        if (current == null || !Objects.equals(current.site(), JiraConnection.configuredSite())
                || current.issue().key().equals(reference.key())) return;
        history.push(new Navigation(current.site(), current.issue(), document.getCaretPosition()));
        loadIssue(current.site(), new DashboardIssue(reference.key(), reference.summary(), "", "", reference.status(), null));
    }

    private void loadIssue(String site, DashboardIssue issue) {
        current = new Navigation(site, issue, 0);
        restoreCaret = 0;
        back.setVisible(!history.isEmpty());
        if (pending != null) pending.cancel(true);
        scrollToComments = false;
        activityIndex = DESCRIPTION_TAB;
        activity.setSelectedIndex(DESCRIPTION_TAB);
        while (activity.getTabCount() > 1) activity.removeTabAt(1);
        timeSummary.clear();
        loaded = null;
        keyLabel.setText(issue.key());
        title.setText(issue.summary());
        metadata.setText("");
        statusLabel.setText("");
        commentSeparators.clear();
        document.setText("");
        notice.setText(text("issue.detail.loading"));
        copy.setEnabled(false);
        configureIssueActions(site, issue);
        pending = new SwingWorker<>() {
            @Override protected LoadedIssue doInBackground() throws Exception {
                return fetchIssue(site, issue.key());
            }

            @Override protected void done() {
                if (this != pending || isCancelled() || project.isDisposed()
                        || !Objects.equals(site, JiraConnection.configuredSite())) return;
                try {
                    var result = get();
                    worklogs = result.entries();
                    epicChildren = result.children();
                    render(result.issue());
                    IssueShortcuts.remember(site, new com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch(
                            result.issue().key(), result.issue().summary()));
                } catch (InterruptedException _) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException _) {
                    notice.setText(text("issue.detail.error"));
                }
            }
        };
        pending.execute();
    }

    private void configureIssueActions(String site, DashboardIssue issue) {
        replaceAction(browse, () -> BrowserUtil.browse(site + "/browse/" + issue.key()));
        replaceAction(log, () -> logTime(site, issue));
        replaceAction(summaryLog, () -> logTime(site, issue));
        replaceAction(editEstimates, () -> {
            if (loaded == null || !Objects.equals(site, JiraConnection.configuredSite())) return;
            int tab = activity.getSelectedIndex();
            if (JiraEstimateDialog.open(project, site, loaded)) {
                refresh(site, issue);
                activityIndex = tab;
            }
        });
        commentAction = new JButton("+ " + text("issue.comment.add"));
        commentAction.addActionListener(_ -> {
            if (JiraCommentDialog.open(project, site, issue.key())) {
                loadIssue(site, issue);
                activityIndex = COMMENTS_TAB;
                scrollToComments = true;
            }
        });
        replaceAction(assign, () -> JiraAssigneeDialog.open(project, site, issue.key(), () -> refresh(site, issue)));
        replaceAction(status, () -> JiraStatusDialog.open(project, site, issue, () -> refresh(site, issue)));
    }

    private static LoadedIssue fetchIssue(String site, String key) throws IOException, InterruptedException {
        var jira = JiraConnection.connect(site);
        if (jira == null) throw new IllegalStateException();
        var details = jira.issues().issueDetails(key);
        List<IssueWorklog> entries = null;
        List<IssueReference> children = List.of();
        try {
            entries = jira.issueTimes().issueWorklogs(key);
        } catch (IOException | RuntimeException _) {
            // Worklogs can be unavailable while the issue is readable.
        }
        if (details.connections().epic()) {
            try {
                children = jira.issues().epicChildren(details.key());
            } catch (IOException | RuntimeException _) {
                children = null;
            }
        }
        return new LoadedIssue(details, entries, children);
    }

    private void logTime(String site, DashboardIssue issue) {
        if (!Objects.equals(site, JiraConnection.configuredSite())) return;
        var draft = WorklogDialogs.logTimeForIssue(project, issue.key(), LocalDate.now(WorklogPeriod.ZONE), LocalTime.NOON);
        if (draft == null || !Objects.equals(site, JiraConnection.configuredSite())) return;
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                var jira = JiraConnection.connect(site);
                if (jira == null) throw new IOException();
                jira.add(draft.key(), draft.interval());
                return null;
            }, text("saving.changes.to.jira"), false, project);
            IssueShortcuts.remember(site, new com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch(
                    issue.key(), loaded == null ? issue.summary() : loaded.summary()));
            refreshTimesheet.run();
            loadIssue(site, issue);
            activityIndex = WORKLOG_TAB;
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying"),
                    text(LOG_TIME_LABEL));
        }
    }

    private void changeWorklog(IssueWorklog worklog, boolean deleting) {
        if (current == null || !worklog.own() || !Objects.equals(current.site(), JiraConnection.configuredSite())) return;
        var target = current;
        String key = target.issue().key();
        var entry = worklog.entry();
        WorklogDialogs.Draft draft = deleting ? null
                : WorklogDialogs.logTime(project, key, entry.day(), entry, LocalTime.NOON, null, null);
        if (deleting ? !WorklogDialogs.confirmDelete(project, key, entry) : draft == null) return;
        if (!Objects.equals(target.site(), JiraConnection.configuredSite())) return;
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                var jira = JiraConnection.connect(target.site());
                if (jira == null) throw new IOException();
                if (deleting) jira.issueTimes().deleteOwnWorklog(key, worklog);
                else jira.issueTimes().editOwnWorklog(key, worklog, draft.interval());
                return null;
            }, text("saving.changes.to.jira"), false, project);
            refreshTimesheet.run();
            loadIssue(target.site(), target.issue());
            activityIndex = WORKLOG_TAB;
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying"),
                    text(deleting ? "delete" : "edit"));
        }
    }

    private void refresh(String site, DashboardIssue issue) {
        refreshLists.run();
        loadIssue(site, issue);
    }

    private static void replaceAction(JButton button, Runnable action) {
        for (var listener : button.getActionListeners()) button.removeActionListener(listener);
        button.addActionListener(_ -> action.run());
    }

    private void render(IssueDetails issue) {
        loaded = issue;
        keyLabel.setText(issue.key());
        title.setText(issue.summary());
        statusLabel.setText(issue.status());
        statusLabel.setForeground(switch (issue.statusCategory()) {
            case "done" -> new JBColor(0x176B43, 0x7AC59A);
            case "indeterminate" -> new JBColor(0x2159AB, 0x87B2FF);
            default -> JBColor.namedColor(MUTED_FOREGROUND, JBColor.GRAY);
        });
        metadata.setText(issue.assignee().isBlank() ? text("issue.detail.unassigned") : issue.assignee());
        renderDocument(issue);
        renderActivity(issue);
        timeSummary.showEstimates(issue, worklogs);
        document.setCaretPosition(Math.min(restoreCaret, document.getDocument().getLength()));
        notice.setText("");
        enableActions();
    }

    private void renderDocument(IssueDetails issue) {
        commentSeparators.clear();
        document.setText("");
        var heading = new SimpleAttributeSet();
        StyleConstants.setBold(heading, true);
        StyleConstants.setFontSize(heading, JBFont.h2().getSize());
        var author = new SimpleAttributeSet();
        StyleConstants.setBold(author, true);
        var muted = new SimpleAttributeSet();
        StyleConstants.setForeground(muted, JBColor.namedColor(MUTED_FOREGROUND, JBColor.GRAY));
        append(text(DESCRIPTION_LABEL) + "\n\n", heading);
        appendBody(issue.description().isBlank() ? text("issue.detail.no.description") : issue.description(), author);
        String fields = issueFields(issue).strip();
        if (!fields.isBlank()) {
            append("\n\n" + text("issue.detail.fields") + "\n\n", heading);
            for (String line : fields.split("\n")) {
                int separator = line.indexOf(": ");
                if (separator > 0) {
                    append(line.substring(0, separator + 2), muted);
                    append(line.substring(separator + 2) + "\n", null);
                } else {
                    append(line + "\n", null);
                }
            }
        }
        renderConnections(issue, heading, muted);
        applySpacing(document);
    }

    private void renderActivity(IssueDetails issue) {
        commentSeparators.clear();
        comments.setText("");
        var author = new SimpleAttributeSet();
        StyleConstants.setBold(author, true);
        var muted = new SimpleAttributeSet();
        StyleConstants.setForeground(muted, JBColor.namedColor(MUTED_FOREGROUND, JBColor.GRAY));
        if (issue.comments().isEmpty()) append(comments, text("issue.detail.no.comments"), muted);
        boolean previous = false;
        for (var comment : issue.comments()) {
            if (previous) {
                commentSeparators.add(comments.getDocument().getLength());
                append(comments, "\n", null);
            }
            previous = true;
            append(comments, comment.author(), author);
            if (!comment.created().isBlank()) {
                var locale = com.maslonka.jiraworklog.i18n.Texts.locale();
                append(comments, "   " + IssueTimestamp.format(comment.created(), locale), muted);
            }
            append(comments, "\n", null);
            appendBody(comments, comment.body(), author);
            append(comments, "\n\n", null);
        }
        applySpacing(comments);
        var commentsPanel = new JPanel(new BorderLayout());
        if (commentAction != null) {
            var commands = new JPanel(new CommandRow());
            commands.add(commentAction);
            commentsPanel.add(commands, BorderLayout.NORTH);
        }
        commentsPanel.add(textScroll(comments), BorderLayout.CENTER);
        activity.addTab(text(COMMENTS_LABEL) + " (" + issue.comments().size() + ")", commentsPanel);
        activity.addTab(text("issue.activity.worklogs"), IssueWorklogTab.create(worklogs, log, entry -> changeWorklog(entry, false),
                entry -> changeWorklog(entry, true)));
        activity.addTab(text("issue.activity.summary"), IssueDailyWorklogTab.create(worklogs));
        activity.setSelectedIndex(activityIndex);
        comments.setCaretPosition(scrollToComments ? comments.getDocument().getLength() : 0);
    }

    private static void applySpacing(JTextPane pane) {
        var spacing = new SimpleAttributeSet();
        float lineHeight = (float) pane.getFontMetrics(pane.getFont()).getHeight();
        StyleConstants.setLineSpacing(spacing, (float) JBUI.scale(3) / lineHeight);
        pane.getStyledDocument().setParagraphAttributes(0, pane.getDocument().getLength(), spacing, false);
    }

    private void renderConnections(IssueDetails issue, SimpleAttributeSet heading, SimpleAttributeSet muted) {
        var related = issue.connections();
        append("\n" + text("issue.connections.title") + "\n\n", heading);
        if (related.parent() != null) {
            addIssueLink(text(related.parentIsEpic() ? "issue.connections.epic" : "issue.connections.parent"),
                    related.parent(), muted);
        }
        for (var link : related.links()) {
            String label = link.relationship().isBlank() ? text("issue.connections.linked") : link.relationship();
            addIssueLink(label, link.issue(), muted);
        }
        for (var subtask : related.subtasks()) {
            addIssueLink(text("issue.connections.subtask"), subtask, muted);
        }
        if (related.epic()) {
            append("\n" + text("issue.connections.children") + "\n", heading);
            if (epicChildren == null) append(text("issue.connections.unavailable") + "\n", muted);
            else if (epicChildren.isEmpty()) append(text("issue.connections.empty") + "\n", muted);
            else appendEpicTable(epicChildren);
        } else if (related.parent() == null && related.links().isEmpty() && related.subtasks().isEmpty()) {
            append(text("issue.connections.empty") + "\n", muted);
        }
    }

    private void addIssueLink(String label, IssueReference reference, SimpleAttributeSet muted) {
        append(label + "  ", muted);
        var link = new JButton(reference.key());
        link.setContentAreaFilled(false);
        link.setBorder(JBUI.Borders.empty(2, 4));
        link.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        link.setToolTipText(reference.summary());
        link.getAccessibleContext().setAccessibleName(label + " · " + reference.key() + " · " + reference.summary());
        link.addActionListener(_ -> navigate(reference));
        appendComponent(link);
        append(reference.summary().isBlank() ? "\n" : "  " + reference.summary() + "\n", null);
    }

    private void appendEpicTable(List<IssueReference> children) {
        var model = new javax.swing.table.AbstractTableModel() {
            private final String[] columns = {"dashboard.key", "summary", "status"};
            @Override public int getRowCount() { return children.size(); }
            @Override public int getColumnCount() { return columns.length; }
            @Override public String getColumnName(int column) { return text(columns[column]); }
            @Override public Object getValueAt(int row, int column) {
                var child = children.get(row);
                return switch (column) {
                    case 0 -> child.key();
                    case 1 -> child.summary();
                    default -> child.status();
                };
            }
        };
        var table = new JBTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getAccessibleContext().setAccessibleName(text("issue.connections.children"));
        table.getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(90));
        table.getColumnModel().getColumn(1).setPreferredWidth(JBUI.scale(210));
        table.getColumnModel().getColumn(2).setPreferredWidth(JBUI.scale(80));
        var renderer = new javax.swing.table.DefaultTableCellRenderer();
        renderer.putClientProperty(DISABLE_HTML, true);
        table.setDefaultRenderer(Object.class, renderer);
        Runnable openSelected = () -> {
            if (table.getSelectedRow() >= 0) navigate(children.get(table.convertRowIndexToModel(table.getSelectedRow())));
        };
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && table.rowAtPoint(event.getPoint()) >= 0) {
                    openSelected.run();
                }
            }
        });
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "openChild");
        table.getActionMap().put("openChild", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { openSelected.run(); }
        });
        var scroll = new JBScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(JBUI.scale(360),
                Math.min(children.size(), 6) * table.getRowHeight() + table.getTableHeader().getPreferredSize().height + 4));
        appendComponent(scroll);
        append("\n", null);
    }

    private void appendComponent(JComponent component) {
        var attributes = new SimpleAttributeSet();
        StyleConstants.setComponent(attributes, component);
        append(" ", attributes);
    }

    private static final java.util.regex.Pattern INLINE_BOLD = java.util.regex.Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final java.util.regex.Pattern LIST_ITEM = java.util.regex.Pattern.compile("^(?:•|\\d+\\.) .+");

    private void appendBody(String body, SimpleAttributeSet emphasis) {
        appendBody(document, body, emphasis);
    }

    private static void appendBody(JTextPane pane, String body, SimpleAttributeSet emphasis) {
        for (var line : body.lines().toList()) {
            int start = pane.getDocument().getLength();
            boolean heading = line.startsWith("# ");
            String content = heading ? line.substring(2) : line;
            var base = heading || (content.endsWith(":") && content.length() < 80) ? emphasis : null;
            var bold = INLINE_BOLD.matcher(content);
            int offset = 0;
            while (bold.find()) {
                append(pane, content.substring(offset, bold.start()), base);
                append(pane, bold.group(1), emphasis);
                offset = bold.end();
            }
            append(pane, content.substring(offset) + "\n", base);
            var paragraph = new SimpleAttributeSet();
            if (LIST_ITEM.matcher(content).matches()) {
                StyleConstants.setLeftIndent(paragraph, (float) JBUI.scale(21));
                StyleConstants.setFirstLineIndent(paragraph, (float) -JBUI.scale(14));
                StyleConstants.setSpaceBelow(paragraph, (float) JBUI.scale(4));
            } else if (!content.isBlank()) {
                StyleConstants.setSpaceBelow(paragraph, (float) JBUI.scale(5));
            }
            pane.getStyledDocument().setParagraphAttributes(start, 1, paragraph, false);
        }
    }

    private void append(String body, SimpleAttributeSet attributes) {
        append(document, body, attributes);
    }

    private static void append(JTextPane pane, String body, SimpleAttributeSet attributes) {
        var content = pane.getStyledDocument();
        try {
            content.insertString(content.getLength(), body, attributes);
        } catch (BadLocationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void enableActions() {
        browse.setEnabled(true);
        log.setEnabled(true);
        copy.setEnabled(true);
        assign.setEnabled(true);
        status.setEnabled(true);
    }

    static String copyText(IssueDetails issue) {
        return issue.key() + " · " + issue.summary() + "\n\n" + issueText(issue)
                + "\n\n" + text(COMMENTS_LABEL) + "\n"
                + (issue.comments().isEmpty() ? text("issue.detail.no.comments") : commentText(issue));
    }

    private static String issueText(IssueDetails issue) {
        return issueFields(issue) + "\n" + text(DESCRIPTION_LABEL) + "\n\n"
                + (issue.description().isBlank() ? text("issue.detail.no.description") : issue.description());
    }

    private static String issueFields(IssueDetails issue) {
        return field("status", issue.status()) + field("issue.detail.assignee", issue.assignee())
                + field("dashboard.type", issue.type()) + field("dashboard.priority", issue.priority())
                + field("issue.detail.severity", issue.severity()) + field("issue.detail.reporter", issue.reporter())
                + field("issue.detail.created", issue.created()) + field("issue.detail.labels", issue.labels())
                + field("issue.detail.components", issue.components());
    }

    private static String field(String key, String value) {
        return value.isBlank() ? "" : text(key) + ": " + value + "\n";
    }

    private static String commentText(IssueDetails issue) {
        return issue.comments().stream().map(comment -> comment.author() + " · " + comment.created() + "\n" + comment.body())
                .collect(Collectors.joining("\n\n"));
    }

    private static JTextArea area() {
        var area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(JBUI.Borders.empty(10, 12));
        return area;
    }
}
