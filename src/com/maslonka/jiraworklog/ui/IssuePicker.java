package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Consumer;

final class IssuePicker {
    private IssuePicker() {}

    private static final class LoadContext {
        private final Project project;
        private final JPanel panel;
        private final DefaultListModel<IssueMatch> matches;
        private final JBList<IssueMatch> results;
        private final JBLabel status;
        private final int[] generation = {0};
        private final Future<?>[] pending = {null};

        private LoadContext(Project project, JPanel panel, DefaultListModel<IssueMatch> matches,
                            JBList<IssueMatch> results, JBLabel status) {
            this.project = project;
            this.panel = panel;
            this.matches = matches;
            this.results = results;
            this.status = status;
        }
    }

    static IssueMatch choose(Project project, String initialQuery) {
        JTextField query = new JTextField(initialQuery, 32);
        query.putClientProperty("JTextField.placeholderText", text("issue.search.placeholder"));
        query.getAccessibleContext().setAccessibleName(text("issue.search.placeholder"));
        JButton search = new JButton(text("search"));
        var matches = new DefaultListModel<IssueMatch>();
        var results = new JBList<>(matches);
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        results.setVisibleRowCount(8);
        results.getAccessibleContext().setAccessibleName(text("jira.search.results"));
        JBLabel status = new JBLabel(text("loading.assigned.issues"));
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(query, BorderLayout.CENTER);
        searchBar.add(search, BorderLayout.EAST);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JBScrollPane(results), BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);

        var context = new LoadContext(project, panel, matches, results, status);
        Consumer<String> load = input -> startLoad(context, input);
        search.addActionListener(event -> load.accept(query.getText()));
        query.addActionListener(event -> load.accept(query.getText()));
        var dialog = new FormDialog(project, text("choose.jira.issue"), text("use.issue"), panel) {
            @Override
            public JComponent getPreferredFocusedComponent() { return query; }

            @Override
            protected ValidationInfo doValidate() {
                return results.getSelectedValue() == null ? new ValidationInfo(text("select.an.issue"), results) : null;
            }
        };
        results.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && results.getSelectedValue() != null
                        && results.getCellBounds(results.getSelectedIndex(), results.getSelectedIndex()).contains(event.getPoint())) {
                    dialog.close(FormDialog.OK_EXIT_CODE);
                }
            }
        });
        SwingUtilities.invokeLater(() -> {
            if (panel.isShowing() && context.generation[0] == 0) {
                load.accept("");
            }
        });
        try {
            return dialog.showAndGet() ? results.getSelectedValue() : null;
        } finally {
            context.generation[0]++;
            if (context.pending[0] != null) {
                context.pending[0].cancel(true);
            }
        }
    }

    private static void startLoad(LoadContext context, String input) {
        int request = ++context.generation[0];
        if (context.pending[0] != null) {
            context.pending[0].cancel(true);
        }
        context.matches.clear();
        String term = input.strip();
        boolean assigned = term.isEmpty();
        String site = JiraConnection.configuredSite();
        if (term.length() > 120 || site == null) {
            context.status.setText(site == null ? text("connect.to.jira.first")
                    : text("enter.an.issue.key.or.summary.up.to.120.characters"));
            return;
        }

        context.status.setText(assigned ? text("loading.assigned.issues") : text("searching.jira.issues"));
        context.pending[0] = ApplicationManager.getApplication().executeOnPooledThread(
                () -> loadIssues(context, term, site, assigned, request));
    }

    private static void loadIssues(LoadContext context, String term, String site, boolean assigned, int request) {
        List<IssueMatch> found = List.of();
        String message;
        try {
            var jira = JiraConnection.connect(site);
            if (jira == null) {
                throw new IOException(text("jira.api.token.is.missing"));
            }
            found = jira.findIssues(term);
            message = assigned ? text("assigned.to.me") + found.size() : text("issues.found") + found.size();
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return;
        } catch (IOException | RuntimeException _) {
            message = text("could.not.load.issues.check.your.jira.connection.or.search.query");
        }
        List<IssueMatch> loaded = found;
        String result = message;
        SwingUtilities.invokeLater(() -> showResults(context, loaded, result, request));
    }

    private static void showResults(LoadContext context, List<IssueMatch> loaded, String message, int request) {
        if (request != context.generation[0] || !context.panel.isShowing() || context.project.isDisposed()) {
            return;
        }
        context.matches.addAll(loaded);
        if (!loaded.isEmpty()) {
            context.results.setSelectedIndex(0);
        }
        context.status.setText(message);
    }
}
