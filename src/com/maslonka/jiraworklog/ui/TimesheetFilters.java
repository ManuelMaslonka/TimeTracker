package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBTextField;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.Locale;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetFilters {
    final JBTextField query = searchField(13);
    final JComboBox<String> project = new JComboBox<>();
    private boolean updating;

    TimesheetFilters() {
        query.getEmptyText().setText(text("dashboard.filter.search"));
        query.getAccessibleContext().setAccessibleName(text("issue.search.placeholder"));
        query.setToolTipText(text("issue.search.placeholder"));
        project.getAccessibleContext().setAccessibleName(text("dashboard.filter.project.label"));
        project.addItem(text("all.projects"));
    }

    static JBTextField searchField(int columns) {
        var field = new com.intellij.ui.components.fields.ExtendableTextField(columns);
        field.addExtension(new com.intellij.ui.components.fields.ExtendableTextComponent.Extension() {
            @Override public javax.swing.Icon getIcon(boolean hovered) { return Look.icon("search"); }
            @Override public boolean isIconBeforeText() { return true; }
        });
        return field;
    }

    void bind(Runnable apply) {
        query.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { apply.run(); }
            @Override public void removeUpdate(DocumentEvent event) { apply.run(); }
            @Override public void changedUpdate(DocumentEvent event) { apply.run(); }
        });
        project.addActionListener(_ -> { if (!updating) apply.run(); });
    }

    void update(WorklogReport report) {
        String previous = (String) project.getSelectedItem();
        var choices = new DefaultComboBoxModel<String>();
        choices.addElement(project.getItemAt(0));
        report.issues().stream().map(TimesheetFilters::projectOf).distinct().sorted().forEach(choices::addElement);
        if (choices.getIndexOf(previous) >= 0) choices.setSelectedItem(previous);
        updating = true;
        project.setModel(choices);
        updating = false;
    }

    WorklogReport filter(WorklogReport report) {
        String term = query.getText().strip().toLowerCase(Locale.ROOT);
        if (term.isEmpty() && project.getSelectedIndex() == 0) return report;
        return new WorklogReport(report.issues().stream()
                .filter(issue -> project.getSelectedIndex() == 0 || projectOf(issue).equals(project.getSelectedItem()))
                .filter(issue -> (issue.key() + " " + issue.summary()).toLowerCase(Locale.ROOT).contains(term))
                .toList());
    }

    private static String projectOf(WorklogReport.Issue issue) {
        int dash = issue.key().lastIndexOf('-');
        return dash < 0 ? issue.key() : issue.key().substring(0, dash);
    }
}
