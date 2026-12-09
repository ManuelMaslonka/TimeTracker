package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraSprintChoice;
import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueSprintPicker extends JPanel {
    final JBTextField query = new JBTextField();
    final JBList<Object> list = new JBList<>();

    IssueSprintPicker(List<JiraSprintChoice> sprints, JiraSprintAssignment current) {
        super(new BorderLayout(0, JBUI.scale(8)));
        query.getEmptyText().setText(text("issue.sprint.search"));
        query.getAccessibleContext().setAccessibleName(text("issue.sprint.search"));
        list.getAccessibleContext().setAccessibleName(text("issue.sprint.choose"));
        list.getEmptyText().setText(text("issue.sprint.no.matches"));
        list.setCellRenderer(new SprintChoiceRenderer(current));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var scroll = new JBScrollPane(list);
        scroll.setPreferredSize(JBUI.size(460, 250));
        add(query, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        Runnable filter = () -> list.setListData(matches(sprints, query.getText()));
        query.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { filter.run(); }
            @Override public void removeUpdate(DocumentEvent event) { filter.run(); }
            @Override public void changedUpdate(DocumentEvent event) { filter.run(); }
        });
        filter.run();
        SprintChoiceRenderer.preselect(list, current);
    }

    Object selected() { return list.getSelectedValue(); }

    static Object[] matches(List<JiraSprintChoice> sprints, String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        return Stream.concat(sprints.stream(), Stream.of(text("issue.sprint.backlog")))
                .filter(option -> option.toString().toLowerCase(Locale.ROOT).contains(term)).toArray();
    }
}
