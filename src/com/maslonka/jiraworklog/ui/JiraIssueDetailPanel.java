package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ide.CopyPasteManager;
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
import java.util.function.Consumer;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssueDetailPanel extends IssueSurface {
    private final Project project;
    private final Runnable refreshLists;
    private final Consumer<String> logIssue;
    private final JTextArea title = area();
    private final JTextPane document = new JTextPane();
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
    private SwingWorker<IssueDetails, Void> pending;
    private IssueDetails loaded;

    JiraIssueDetailPanel(Project project, Runnable refreshLists, Consumer<String> logIssue) {
        super(new BorderLayout());
        this.project = project;
        this.refreshLists = refreshLists;
        this.logIssue = logIssue;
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
        eyebrow.add(keyLabel, BorderLayout.CENTER);
        eyebrow.add(close, BorderLayout.EAST);
        header.add(eyebrow, BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        var issueMeta = new JPanel(new CommandRow());
        issueMeta.setOpaque(false);
        statusLabel.putClientProperty("html.disable", true);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
        issueMeta.add(statusLabel);
        issueMeta.add(metadata);
        header.add(issueMeta, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        document.setEditable(false);
        document.setOpaque(false);
        document.setFont(JBFont.regular().deriveFont(Font.PLAIN));
        document.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        document.setBorder(JBUI.Borders.empty(14, 0));
        document.getAccessibleContext().setAccessibleName(text("issue.detail.details"));
        var scroll = new JBScrollPane(document);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new CommandRow());
        actions.setOpaque(false);
        for (var button : new JButton[]{log, status, assign, copy, browse}) actions.add(button);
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

    void onClose(Runnable action) {
        close.addActionListener(event -> {
            if (pending != null) pending.cancel(true);
            loaded = null;
            action.run();
        });
    }

    void open(String site, DashboardIssue issue) {
        if (pending != null) pending.cancel(true);
        loaded = null;
        keyLabel.setText(issue.key());
        title.setText(issue.summary());
        metadata.setText("");
        statusLabel.setText("");
        document.setText("");
        notice.setText(text("issue.detail.loading"));
        copy.setEnabled(false);
        replaceAction(browse, () -> BrowserUtil.browse(site + "/browse/" + issue.key()));
        replaceAction(log, () -> {
            if (Objects.equals(site, JiraConnection.configuredSite())) logIssue.accept(issue.key());
        });
        replaceAction(assign, () -> JiraAssigneeDialog.open(project, site, issue.key(), () -> refresh(site, issue)));
        replaceAction(status, () -> JiraStatusDialog.open(project, site, issue, () -> refresh(site, issue)));
        pending = new SwingWorker<>() {
            @Override protected IssueDetails doInBackground() throws Exception {
                var jira = JiraConnection.connect(site);
                if (jira == null) throw new IllegalStateException();
                return jira.issueDetails(issue.key());
            }

            @Override protected void done() {
                if (this != pending || isCancelled() || project.isDisposed()
                        || !Objects.equals(site, JiraConnection.configuredSite())) return;
                try {
                    render(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    notice.setText(text("issue.detail.error"));
                }
            }
        };
        pending.execute();
    }

    private void refresh(String site, DashboardIssue issue) {
        refreshLists.run();
        open(site, issue);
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
        metadata.setText(issue.assignee());
        renderDocument(issue);
        document.setCaretPosition(0);
        notice.setText("");
        setActions(true);
    }

    private void renderDocument(IssueDetails issue) {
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
        append("\n" + text("issue.detail.comments") + " (" + issue.comments().size() + ")\n\n", heading);
        if (issue.comments().isEmpty()) append(text("issue.detail.no.comments"), muted);
        for (var comment : issue.comments()) {
            append(comment.author(), author);
            if (!comment.created().isBlank()) append("   " + comment.created(), muted);
            append("\n", null);
            appendBody(comment.body(), author);
            append("\n\n", null);
        }
        var spacing = new SimpleAttributeSet();
        float lineHeight = document.getFontMetrics(document.getFont()).getHeight();
        StyleConstants.setLineSpacing(spacing, JBUI.scale(3) / lineHeight);
        document.getStyledDocument().setParagraphAttributes(0, document.getDocument().getLength(), spacing, false);
    }

    private static final java.util.regex.Pattern INLINE_BOLD = java.util.regex.Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final java.util.regex.Pattern LIST_ITEM = java.util.regex.Pattern.compile("^(?:•|[0-9]+\\.) .+");

    private void appendBody(String body, SimpleAttributeSet emphasis) {
        for (var line : body.lines().toList()) {
            int start = document.getDocument().getLength();
            boolean heading = line.startsWith("# ");
            String content = heading ? line.substring(2) : line;
            var base = heading || (content.endsWith(":") && content.length() < 80) ? emphasis : null;
            var bold = INLINE_BOLD.matcher(content);
            int offset = 0;
            while (bold.find()) {
                append(content.substring(offset, bold.start()), base);
                append(bold.group(1), emphasis);
                offset = bold.end();
            }
            append(content.substring(offset) + "\n", base);
            var paragraph = new SimpleAttributeSet();
            if (LIST_ITEM.matcher(content).matches()) {
                StyleConstants.setLeftIndent(paragraph, JBUI.scale(21));
                StyleConstants.setFirstLineIndent(paragraph, -JBUI.scale(14));
                StyleConstants.setSpaceBelow(paragraph, JBUI.scale(4));
            } else if (!content.isBlank()) {
                StyleConstants.setSpaceBelow(paragraph, JBUI.scale(5));
            }
            document.getStyledDocument().setParagraphAttributes(start, 1, paragraph, false);
        }
    }

    private void append(String body, SimpleAttributeSet attributes) {
        var content = document.getStyledDocument();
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
