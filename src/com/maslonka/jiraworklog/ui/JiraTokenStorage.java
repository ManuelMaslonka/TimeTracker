package com.maslonka.jiraworklog.ui;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraTokenStorage {
    private JiraTokenStorage() {}

    static Credentials existing(Project project, PasswordSafe safe, String site) {
        return ProgressManager.getInstance().runProcessWithProgressSynchronously(
                () -> site.isBlank() ? null : safe.get(JiraConnection.credentialsFor(site)),
                text("loading.jira.connection"), false, project);
    }

    static String tokenStatus(PasswordSafe safe, boolean hasSavedToken) {
        if (safe.isMemoryOnly()) {
            return text("password.safe.is.set.to.memory.only");
        }
        return hasSavedToken ? text("token.loaded.from.password.safe") : text("token.missing");
    }

    static boolean persistToken(PasswordSafe safe, Project project,
                                        CredentialAttributes attributes, String account, String token) {
        return ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
            if (safe.isMemoryOnly()) {
                return false;
            }
            safe.set(attributes, new Credentials(account, token));
            var saved = safe.get(attributes);
            return saved != null && account.equalsIgnoreCase(saved.getUserName())
                    && token.equals(saved.getPasswordAsString())
                    && !safe.isPasswordStoredOnlyInMemory(attributes, saved);
        }, text("saving.jira.token"), false, project);
    }

}
