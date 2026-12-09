package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;
import com.maslonka.jiraworklog.infrastructure.JiraSprintChoice;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class SprintChoiceRenderer extends DefaultListCellRenderer {
    private final transient JiraSprintAssignment current;

    SprintChoiceRenderer(JiraSprintAssignment current) { this.current = current; }

    @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
        String label = value.toString();
        if (isCurrent(value, current)) label = text("issue.sprint.current") + " · " + label;
        return super.getListCellRendererComponent(list, label, index, selected, focus);
    }

    static boolean isCurrent(Object option, JiraSprintAssignment current) {
        if (current == null) return false;
        if (option instanceof JiraSprintChoice sprint) return current.id() != null && current.id() == sprint.id();
        return current.id() == null && text("issue.sprint.backlog").equals(option);
    }

    static void preselect(JList<?> list, JiraSprintAssignment current) {
        for (int i = 0; i < list.getModel().getSize(); i++) {
            if (isCurrent(list.getModel().getElementAt(i), current)) {
                list.setSelectedIndex(i);
                list.ensureIndexIsVisible(i);
                return;
            }
        }
    }
}
