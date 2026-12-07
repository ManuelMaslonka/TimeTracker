package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.util.List;
import java.util.function.IntFunction;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProjectIssueFilters {
    private final JTextField search = new JTextField(13);
    private final IssueFilterMenu project;
    private final IssueFilterMenu type;
    private final IssueFilterMenu status;
    private final IssueFilterMenu assignee;
    private final Runnable apply;

    ProjectIssueFilters(JTable table, TableModel model, IntFunction<DashboardIssue> issueAt, Runnable refresh) {
        project = new IssueFilterMenu(text("dashboard.filter.project.label"), _ -> AllIcons.Nodes.Project, this::apply, refresh);
        type = new IssueFilterMenu(text("dashboard.type"), JiraIssueIcons::type, this::apply, refresh);
        status = new IssueFilterMenu(text("status"), _ -> JiraIssueIcons.STATUS, this::apply, refresh);
        assignee = new IssueFilterMenu(text("issue.detail.assignee"), _ -> AllIcons.General.User, this::apply, refresh);
        apply = IssuePageFilter.bind(table, model, issueAt, issue -> project.matches(issue.projectKey())
                && type.matches(issue.type()) && status.matches(issue.status()) && assignee.matches(assignee(issue)), search);
    }

    private void apply() { apply.run(); }

    void addTo(JPanel commands) {
        search.putClientProperty("JTextField.placeholderText", text("dashboard.filter.search"));
        search.getAccessibleContext().setAccessibleName(text("dashboard.filter.search"));
        var reset = new JButton(AllIcons.Actions.Close);
        reset.setToolTipText(text("dashboard.filter.reset"));
        reset.getAccessibleContext().setAccessibleName(text("dashboard.filter.reset"));
        var filters = List.of(project, type, status, assignee);
        reset.addActionListener(_ -> { search.setText(""); filters.forEach(IssueFilterMenu::clear); });
        commands.add(search);
        filters.forEach(commands::add);
        commands.add(reset);
    }

    void updateOptions(List<DashboardIssue> issues) {
        project.options(issues.stream().map(DashboardIssue::projectKey).toList());
        type.options(issues.stream().map(DashboardIssue::type).filter(value -> !value.isBlank()).toList());
        status.options(issues.stream().map(DashboardIssue::status).filter(value -> !value.isBlank()).toList());
        assignee.options(issues.stream().map(ProjectIssueFilters::assignee).toList());
    }

    private static String assignee(DashboardIssue issue) {
        return issue.assignee().isBlank() ? text("issue.detail.unassigned") : issue.assignee();
    }
}
