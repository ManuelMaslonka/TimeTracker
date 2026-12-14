package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.intellij.ui.table.JBTable;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.function.Consumer;

final class ProgressPanel extends JPanel {
    private final ProgressTableModel model = new ProgressTableModel();
    private final ProgressTable table = new ProgressTable(model);
    private final transient ProgressLoader loader;
    private final ProgressActions actions;
    private final JBLabel status = new JBLabel();

    ProgressPanel(Project project) {
        super(new BorderLayout());

        loader = new ProgressLoader(project);
        actions = new ProgressActions(project, table, model, this::reload);
        add(actions, BorderLayout.NORTH);
        add(new ProgressFilesPane(project, table, model), BorderLayout.CENTER);
        status.setBorder(JBUI.Borders.empty(5, 8));
        add(status, BorderLayout.SOUTH);
    }

    JBTable focusTable() { return table; }

    void onLogTime(Consumer<String> openWorklog) { actions.onLogTime(openWorklog); }

    void reload() {
        loader.reload(() -> {
            actions.loading(true);
            status.setText(text("loading.tasks"));
        }, this::showSnapshot);
    }

    private void showSnapshot(LocalTaskFolder.Snapshot snapshot) {
        table.clearSelection();
        model.setRows(snapshot.rows());
        status.setText(snapshot.message());
        actions.loading(false);
    }

}
