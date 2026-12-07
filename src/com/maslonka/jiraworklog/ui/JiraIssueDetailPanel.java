package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueWorklog;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueReference;
import com.intellij.ui.table.JBTable;
import com.intellij.ide.BrowserUtil;
import com.intellij.ui.JBColor;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.JBFont;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueDetails;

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
    private final Project project;
    private final Runnable refreshLists;
    private final Runnable refreshTimesheet;
    private final List<Integer> commentSeparators = new ArrayList<>();
    private JButton commentAction;
    private List<IssueReference> epicChildren;
    private final java.util.Deque<Navigation> history = new java.util.ArrayDeque<>();
    private Navigation current;
    private int restoreCaret;
    private List<IssueWorklog> worklogs;
    private final JTabbedPane activity = new JTabbedPane();
    private final JButton summaryLog = new JButton(text("log.time.label"));
    private final IssueTimeSummary timeSummary = new IssueTimeSummary(summaryLog);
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
    private final JButton log = new JButton(text("log.time.label"));
    private final JButton copy = new JButton(text("issue.detail.copy"));
    private final JButton assign = new JButton(text("issue.detail.assign"));
    private final JButton status = new JButton(text("dashboard.change.status"));
    private final JButton close = new JButton("×");
    private final JButton back = new JButton("‹ " + text("issue.connections.back"));
    private record Navigation(String site, DashboardIssue issue, int caret) {}
    private record LoadedIssue(IssueDetails issue, List<IssueWorklog> worklogs, List<IssueReference> children) {}
    private SwingWorker<LoadedIssue, Void> pending;
    private IssueDetails loaded;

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
        metadata.putClientProperty("html.disable", true);
        metadata.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        close.setToolTipText(text("issue.detail.close"));
        close.getAccessibleContext().setAccessibleName(text("issue.detail.close"));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel eyebrow = new JPanel(new BorderLayout());
        eyebrow.setOpaque(false);
        var navigation = new JPanel(new CommandRow());
        navigation.setOpaque(false);
        back.setVisible(false);
        back.addActionListener(event -> {
            if (!history.isEmpty()) {
                var previous = history.pop();
                loadIssue(previous.site(), previous.issue());
                restoreCaret = previous.caret();
            }
        });
        navigation.add(back);
        navigation.add(keyLabel);
        eyebrow.add(navigation, BorderLayout.CENTER);
        eyebrow.add(close, BorderLayout.EAST);
        header.add(eyebrow, BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        var issueMeta = new JPanel(new CommandRow());
        issueMeta.setOpaque(false);
        statusLabel.putClientProperty("html.disable", true);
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
        comments.getAccessibleContext().setAccessibleName(text("issue.detail.comments"));
        var content = new JPanel(new java.awt.GridLayout(2, 1, 0, JBUI.scale(8)));
        content.setOpaque(false);
        content.add(textScroll(document));
        content.add(activity);
        add(content, BorderLayout.CENTER);

        JPanel actions = new JPanel(new CommandRow());
        actions.setOpaque(false);
        for (var button : new JButton[]{copy, browse}) actions.add(button);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(actions, BorderLayout.CENTER);
        notice.setBorder(JBUI.Borders.empty(0, 4, 2, 4));
        footer.add(notice, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        copy.addActionListener(event -> {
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
        close.addActionListener(event -> {
            if (pending != null) pending.cancel(true);
            loaded = null;
            current = null;
            history.clear();
            action.run();
        });
    }

    void open(String site, DashboardIssue issue) {
        history.clear();
        loadIssue(site, issue);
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
        activityIndex = 0;
        activity.removeAll();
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
        replaceAction(browse, () -> BrowserUtil.browse(site + "/browse/" + issue.key()));
        replaceAction(log, () -> logTime(site, issue));
        replaceAction(summaryLog, () -> logTime(site, issue));
        commentAction = new JButton("+ " + text("issue.comment.add"));
        commentAction.addActionListener(event -> {
            if (JiraCommentDialog.open(project, site, issue.key())) {
                loadIssue(site, issue);
                scrollToComments = true;
            }
        });
        replaceAction(assign, () -> JiraAssigneeDialog.open(project, site, issue.key(), () -> refresh(site, issue)));
        replaceAction(status, () -> JiraStatusDialog.open(project, site, issue, () -> refresh(site, issue)));
        pending = new SwingWorker<>() {
            @Override protected LoadedIssue doInBackground() throws Exception {
                var jira = JiraConnection.connect(site);
                if (jira == null) throw new IllegalStateException();
                var details = jira.issueDetails(issue.key());
                List<IssueWorklog> worklogs = null;
                List<IssueReference> children = List.of();
                try {
                    worklogs = jira.issueWorklogs(issue.key());
                } catch (IOException | RuntimeException ignored) {
                    // Worklogs can be unavailable while the issue is readable.
                }
                if (details.connections().epic()) {
                    try {
                        children = jira.epicChildren(details.key());
                    } catch (IOException | RuntimeException ignored) {
                        children = null;
                    }
                }
                return new LoadedIssue(details, worklogs, children);
            }

            @Override protected void done() {
                if (this != pending || isCancelled() || project.isDisposed()
                        || !Objects.equals(site, JiraConnection.configuredSite())) return;
                try {
                    var result = get();
                    worklogs = result.worklogs();
                    epicChildren = result.children();
                    render(result.issue());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    notice.setText(text("issue.detail.error"));
                }
            }
        };
        pending.execute();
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
            refreshTimesheet.run();
            loadIssue(site, issue);
            activityIndex = 1;
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying"),
                    text("log.time.label"));
        }
    }

    private void refresh(String site, DashboardIssue issue) {
        refreshLists.run();
        loadIssue(site, issue);
    }

    private static void replaceAction(JButton button, Runnable action) {
        for (var listener : button.getActionListeners()) button.removeActionListener(listener);
        button.addActionListener(event -> action.run());
    }

    private void render(IssueDetails issue) {
        loaded = issue;
        keyLabel.setText(issue.key());
        title.setText(issue.summary());
        statusLabel.setText(issue.status());
        statusLabel.setForeground(switch (issue.statusCategory()) {
            case "done" -> new JBColor(0x176B43, 0x7AC59A);
            case "indeterminate" -> new JBColor(0x2159AB, 0x87B2FF);
            default -> JBColor.namedColor("Label.infoForeground", JBColor.GRAY);
        });
        metadata.setText(issue.assignee().isBlank() ? text("issue.detail.unassigned") : issue.assignee());
        renderDocument(issue);
        renderActivity(issue);
        timeSummary.showEstimates(issue, worklogs);
        document.setCaretPosition(Math.min(restoreCaret, document.getDocument().getLength()));
        notice.setText("");
        setActions(true);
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
        StyleConstants.setForeground(muted, JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        append(text("issue.detail.description") + "\n\n", heading);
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
        StyleConstants.setForeground(muted, JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        if (issue.comments().isEmpty()) append(comments, text("issue.detail.no.comments"), muted);
        boolean previous = false;
        for (var comment : issue.comments()) {
            if (previous) {
                commentSeparators.add(comments.getDocument().getLength());
                append(comments, "\n", null);
            }
            previous = true;
            append(comments, comment.author(), author);
            if (!comment.created().isBlank()) append(comments, "   " + comment.created(), muted);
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
        activity.removeAll();
        activity.addTab(text("issue.detail.comments") + " (" + issue.comments().size() + ")", commentsPanel);
        activity.addTab(text("issue.activity.worklogs"), IssueTimeSummary.worklogTab(worklogs, log));
        activity.addTab(text("issue.activity.summary"), IssueTimeSummary.dailyTab(worklogs));
        activity.setSelectedIndex(activityIndex);
        comments.setCaretPosition(scrollToComments ? comments.getDocument().getLength() : 0);
    }

    private static void applySpacing(JTextPane pane) {
        var spacing = new SimpleAttributeSet();
        float lineHeight = pane.getFontMetrics(pane.getFont()).getHeight();
        StyleConstants.setLineSpacing(spacing, JBUI.scale(3) / lineHeight);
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
        link.setToolTipText(reference.summary());
        link.getAccessibleContext().setAccessibleName(label + " · " + reference.key() + " · " + reference.summary());
        link.addActionListener(event -> navigate(reference));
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
        renderer.putClientProperty("html.disable", true);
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
    private static final java.util.regex.Pattern LIST_ITEM = java.util.regex.Pattern.compile("^(?:•|[0-9]+\\.) .+");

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
                StyleConstants.setLeftIndent(paragraph, JBUI.scale(21));
                StyleConstants.setFirstLineIndent(paragraph, -JBUI.scale(14));
                StyleConstants.setSpaceBelow(paragraph, JBUI.scale(4));
            } else if (!content.isBlank()) {
                StyleConstants.setSpaceBelow(paragraph, JBUI.scale(5));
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

    private void setActions(boolean enabled) {
        browse.setEnabled(enabled);
        log.setEnabled(enabled);
        copy.setEnabled(enabled);
        assign.setEnabled(enabled);
        status.setEnabled(enabled);
    }

    static String copyText(IssueDetails issue) {
        return issue.key() + " · " + issue.summary() + "\n\n" + issueText(issue)
                + "\n\n" + text("issue.detail.comments") + "\n"
                + (issue.comments().isEmpty() ? text("issue.detail.no.comments") : commentText(issue));
    }

    private static String issueText(IssueDetails issue) {
        return issueFields(issue) + "\n" + text("issue.detail.description") + "\n\n"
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
