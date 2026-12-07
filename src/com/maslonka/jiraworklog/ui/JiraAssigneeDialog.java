package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.AssignableUser;

import javax.swing.*;
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeDialog {
    private JiraAssigneeDialog() {}

    static void open(Project project, String site, String key, Runnable refresh) {
        String title = text("issue.detail.assign") + " · " + key;
        var query = new JTextField(22);
        query.getAccessibleContext().setAccessibleName(text("issue.detail.search.people"));
        query.putClientProperty("JTextField.placeholderText", text("issue.detail.search.people"));
        var model = new DefaultListModel<AssignableUser>();
        var users = new JBList<>(model);
        users.getAccessibleContext().setAccessibleName(text("issue.detail.assignee"));
        users.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var notice = new JLabel(" ");
        var search = new JButton(text("search"));
        var toolbar = new JPanel(new BorderLayout(6, 0));
        toolbar.add(query, BorderLayout.CENTER);
        toolbar.add(search, BorderLayout.EAST);
        var content = new JPanel(new BorderLayout(0, 6));
        var scroll = new JBScrollPane(users);
        scroll.setPreferredSize(JBUI.size(440, 230));
        content.add(toolbar, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(notice, BorderLayout.SOUTH);
        var dialog = new FormDialog(project, title, text("issue.detail.assign"), content) {
            @Override protected ValidationInfo doValidate() {
                return users.getSelectedValue() == null
                        ? new ValidationInfo(text("issue.detail.select.person"), users) : null;
            }

            @Override public JComponent getPreferredFocusedComponent() { return query; }
        };

        class Search {
            private SwingWorker<List<AssignableUser>, Void> active;

            void cancel() {
                if (active != null) active.cancel(true);
            }

            void load() {
                cancel();
                model.clear();
                String term = query.getText().strip();
                notice.setText(text("issue.detail.searching.people"));
                active = new SwingWorker<>() {
                    @Override protected List<AssignableUser> doInBackground() throws Exception {
                        return connect(site).assignableUsers(key, term);
                    }

                    @Override protected void done() {
                        if (isCancelled() || this != active || dialog.isDisposed()) return;
                        try {
                            var found = get();
                            found.forEach(model::addElement);
                            notice.setText(found.isEmpty() ? text("issue.detail.no.people") : "");
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        } catch (ExecutionException ex) {
                            notice.setText(text("issue.detail.people.error"));
                        }
                    }
                };
                active.execute();
            }
        }

        var lookup = new Search();
        search.addActionListener(event -> lookup.load());
        query.addActionListener(event -> lookup.load());
        query.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent event) { edited(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent event) { edited(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent event) { edited(); }

            private void edited() {
                lookup.cancel();
                model.clear();
                notice.setText(text("issue.detail.search.people"));
            }
        });
        lookup.load();
        boolean confirmed;
        try {
            confirmed = dialog.showAndGet();
        } finally {
            lookup.cancel();
        }
        if (!confirmed) return;

        if (!Objects.equals(site, JiraConnection.configuredSite())) {
            Messages.showWarningDialog(project, text("dashboard.transitions.connection"), title);
            return;
        }

        var selected = users.getSelectedValue();
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                connect(site).assignIssue(key, selected);
                return null;
            }, title, false, project);
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("issue.detail.assign.error"), title);
        } finally {
            refresh.run();
        }
    }

    private static JiraWorklogs connect(String site) throws IOException {
        var jira = JiraConnection.connect(site);
        if (jira == null) throw new IOException();
        return jira;
    }
}
