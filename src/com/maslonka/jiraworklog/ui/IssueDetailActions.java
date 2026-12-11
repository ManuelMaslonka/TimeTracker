package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ide.BrowserUtil;
import com.intellij.openapi.ide.CopyPasteManager;
import java.awt.datatransfer.StringSelection;
import java.util.function.Function;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import static com.maslonka.jiraworklog.i18n.Texts.text;
import static com.maslonka.jiraworklog.ui.IssueButtonAction.replace;

final class IssueDetailActions {
    private final Project project;
    private final IssueDetailSession session;
    private final Runnable refreshLists;

    IssueDetailActions(Project project, IssueDetailSession session, Runnable refreshLists) {
        this.project = project;
        this.session = session;
        this.refreshLists = refreshLists;
        session.view.footer.watch.addActionListener(_ -> session.view.footer.watch.toggle(project, session, refreshLists));
        session.view.footer.copy.addActionListener(_ -> copy(IssueClipboardText::copyText, "issue.detail.copied"));
        session.view.footer.copyCommit.addActionListener(_ -> copy(IssueClipboardText::commitText, "issue.detail.commit.copied"));
    }

    private void copy(Function<IssueDetails, String> format, String notice) {
        if (session.loaded == null) return;
        CopyPasteManager.getInstance().setContents(new StringSelection(format.apply(session.loaded)));
        session.view.footer.notice.setText(text(notice));
    }

    void bind(IssueDetailLocation target) {
        var view = session.view;
        view.tabs.descriptionActions.bind(project, target, () -> session.reopen(target, IssueDetailTabs.DESCRIPTION));
        String site = target.site();
        var issue = target.issue();
        replace(view.footer.browse, () -> BrowserUtil.browse(site + "/browse/" + issue.key()));
        replace(view.tabs.log, () -> session.worklogs.log(target));
        replace(view.summaryLog, () -> session.worklogs.log(target));
        replace(view.editEstimates, () -> IssueDetailEditCommands.estimates(project, session, target, refreshLists));
        replace(view.tabs.comment, () -> IssueDetailEditCommands.comment(project, session, target));
        Runnable refresh = () -> { refreshLists.run(); session.reopen(target, IssueDetailTabs.DESCRIPTION); };
        replace(view.header.assign, () -> JiraAssigneeDialog.open(project, site, issue.key(), refresh));
        replace(view.header.sprint.change, () -> IssueSprintDialog.open(project, target, view.header.sprint.assignment(), refresh));
        replace(view.header.status, () -> JiraStatusDialog.open(project, site, issue, refresh));
    }
}
