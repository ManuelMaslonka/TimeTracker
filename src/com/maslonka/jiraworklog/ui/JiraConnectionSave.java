package com.maslonka.jiraworklog.ui;

import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import java.util.Arrays;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraConnectionSave {
    private JiraConnectionSave() {}

    static boolean save(Project project, PasswordSafe safe, JiraConnectionFields form, String site) {
        char[] secret = form.password();
        try {
            String replacement = new String(secret).strip();
            if (!replacement.isEmpty()) {
                String account = form.account();
                boolean stored = JiraTokenStorage.persistToken(safe, project, JiraConnection.credentialsFor(site), account, replacement);
                if (!stored) {
                    Messages.showErrorDialog(project,
                            text("password.safe.could.not.confirm.persistent.storage.check.your.ide.password.settings"),
                            "Jira Worklog Tracker");
                    return false;
                }
            }
            return true;
        } finally {
            Arrays.fill(secret, '\0');
            form.clearPassword();
        }
    }
}
