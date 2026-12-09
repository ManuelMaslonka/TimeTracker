package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailTabs extends JTabbedPane {
    static final int DESCRIPTION = 0;
    static final int COMMENTS = 1;
    static final int WORKLOG = 2;
    final IssueDescriptionActions descriptionActions = new IssueDescriptionActions();
    final JTextPane document = new JTextPane();
    final JButton log = PluginButtons.button(text("log.time.label"));
    final JButton comment = PluginButtons.button("+ " + text("issue.comment.add"));
    private final IssueCommentsPane comments = new IssueCommentsPane();
    int desiredTab;
    boolean scrollToComments;

    IssueDetailTabs() {
        document.getAccessibleContext().setAccessibleName(text("issue.detail.details"));
        addTab(text("issue.detail.description"), descriptionActions.panel(document));
    }

    void reset() {
        descriptionActions.ready(false);
        scrollToComments = false;
        desiredTab = DESCRIPTION;
        setSelectedIndex(DESCRIPTION);
        while (getTabCount() > 1) removeTabAt(1);
        comments.separators.clear();
        IssueImagePreviewLoader.cancel(document);
        document.setText("");
    }

    void show(IssueDetailLoader.LoadedIssue data, IssueDetailWorklogActions actions) {
        var issue = data.issue();
        addTab(text("issue.detail.comments") + " (" + issue.comments().size() + ")", comments.panel(issue, comment));
        addTab(text("issue.activity.worklogs"), IssueWorklogTab.create(data.entries(), log, entry -> actions.change(entry, false),
                entry -> actions.change(entry, true)));
        addTab(text("issue.activity.summary"), IssueDailyWorklogTab.create(data.entries()));
        setSelectedIndex(desiredTab);
        comments.setCaretPosition(scrollToComments ? comments.getDocument().getLength() : 0);
        log.setEnabled(true);
        descriptionActions.ready(true);
    }
}
