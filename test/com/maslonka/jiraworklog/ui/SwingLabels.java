package com.maslonka.jiraworklog.ui;

import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.util.List;

final class SwingLabels {
    private SwingLabels() {}
    static void collectLabels(Component component, List<String> labels) {
        if (component instanceof JLabel label) labels.add(label.getText());
        if (component instanceof Container parent) {
            for (var child : parent.getComponents()) collectLabels(child, labels);
        }
    }
}
