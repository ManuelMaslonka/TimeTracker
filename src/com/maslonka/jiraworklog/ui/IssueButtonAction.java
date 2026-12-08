package com.maslonka.jiraworklog.ui;

import javax.swing.JButton;

final class IssueButtonAction {
    private IssueButtonAction() {}

    static void replace(JButton button, Runnable action) {
        for (var listener : button.getActionListeners()) button.removeActionListener(listener);
        button.addActionListener(_ -> action.run());
    }
}
