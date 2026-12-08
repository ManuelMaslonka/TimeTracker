package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailSession {
    final IssueDetailView view = new IssueDetailView();
    final IssueDetailNavigation navigation = new IssueDetailNavigation(this);
    final IssueDetailWorklogActions worklogs;
    private final IssueDetailAsync loader;
    private final IssueDetailActions actions;
    IssueDetailLocation current;
    IssueDetails loaded;

    IssueDetailSession(Project project, Runnable refreshLists, Runnable refreshTimesheet) {
        loader = new IssueDetailAsync(project);
        worklogs = new IssueDetailWorklogActions(project, this, refreshTimesheet);
        actions = new IssueDetailActions(project, this, refreshLists);
    }

    void load(IssueDetailLocation location) {
        current = location;
        navigation.updateBack();
        loaded = null;
        view.loading(location.issue());
        actions.bind(location);
        loader.load(location, this::show, () -> view.footer.notice.setText(text("issue.detail.error")));
    }

    void reopen(IssueDetailLocation location, int tab) {
        load(new IssueDetailLocation(location.site(), location.issue(), 0));
        view.tabs.desiredTab = tab;
    }

    private void show(IssueDetailLoader.LoadedIssue result) {
        loaded = result.issue();
        var target = current;
        view.show(result, navigation, worklogs, target, () -> reopen(target, IssueDetailTabs.DESCRIPTION));
    }

    void close() {
        loader.cancel();
        IssueImagePreviewLoader.cancel(view.tabs.document);
        current = null;
        loaded = null;
    }
}
