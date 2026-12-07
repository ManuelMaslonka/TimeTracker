package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;

import javax.swing.*;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraEstimateForm extends JPanel {
    private static final String ESTIMATE_INPUT = "issue.estimate.input";
    private final String previousOriginal;
    private final String previousRemaining;
    private final JTextField original;
    private final JTextField remaining;

    JiraEstimateForm(IssueDetails issue) {
        super(new BorderLayout(0, 8));
        previousOriginal = JiraEstimateInput.display(issue.originalSeconds());
        previousRemaining = JiraEstimateInput.display(issue.remainingSeconds());
        original = new JTextField(previousOriginal, 14);
        remaining = new JTextField(previousRemaining, 14);
        var content = FormDialog.fields(text("issue.worklog.original"), original, text("dashboard.estimate"), remaining);
        for (var field : java.util.List.of(content, original, remaining)) field.setToolTipText(text(ESTIMATE_INPUT));
        add(content);
        add(new JLabel(text(ESTIMATE_INPUT)), java.awt.BorderLayout.SOUTH);
    }

    ValidationInfo validateFields() {
        var error = validateEstimate(original, previousOriginal);
        return error != null ? error : validateEstimate(remaining, previousRemaining);
    }

    String newOriginal() { return JiraEstimateInput.changedValue(original.getText(), previousOriginal); }
    String newRemaining() { return JiraEstimateInput.changedValue(remaining.getText(), previousRemaining); }

    private static ValidationInfo validateEstimate(JTextField field, String previous) {
        try {
            JiraEstimateInput.changedValue(field.getText(), previous);
            return null;
        } catch (IllegalArgumentException ex) {
            return new ValidationInfo(ex.getMessage(), field);
        }
    }

}
