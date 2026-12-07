package com.maslonka.jiraworklog.ui;

import com.intellij.credentialStore.Credentials;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.util.Arrays;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraConnectionValidation {
    private JiraConnectionValidation() {}

    static ValidationInfo validate(JTextField url, JTextField email, JPasswordField token,
                                                     String current, Credentials existing, boolean hasSavedToken) {
        String site;
        try {
            site = JiraWorklogs.site(url.getText());
        } catch (IllegalArgumentException _) {
            return new ValidationInfo(text("enter.an.https.url.on.atlassian.net"), url);
        }
        if (!email.getText().strip().matches("[^\\s:@]+@[^\\s:@]+")) {
            return new ValidationInfo(text("enter.your.jira.account.email"), email);
        }
        char[] secret = token.getPassword();
        try {
            boolean sameConnection = hasSavedToken && site.equals(current)
                    && email.getText().strip().equalsIgnoreCase(existing.getUserName());
            if (new String(secret).isBlank() && !sameConnection) {
                return new ValidationInfo(text("enter.an.api.token.for.this.account.and.jira.url"), token);
            }
            return null;
        } finally {
            Arrays.fill(secret, '\0');
        }
    }

}
