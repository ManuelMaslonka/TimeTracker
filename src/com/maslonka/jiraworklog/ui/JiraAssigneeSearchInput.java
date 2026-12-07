package com.maslonka.jiraworklog.ui;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeSearchInput {
    private JiraAssigneeSearchInput() {}

    static void bind(JiraAssigneeForm form, JiraAssigneeSearch lookup) {
        form.query().addActionListener(_ -> lookup.load());
        form.query().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { edited(); }
            @Override public void removeUpdate(DocumentEvent event) { edited(); }
            @Override public void changedUpdate(DocumentEvent event) { edited(); }

            private void edited() {
                lookup.cancel();
                form.model().clear();
                form.notice().setText(text("issue.detail.search.people"));
            }
        });
    }
}
