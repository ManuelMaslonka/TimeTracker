package com.maslonka.jiraworklog.ui;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.ide.BrowserUtil;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.util.Arrays;

final class JiraConnection {
    private static final String TOKEN_URL = "https://id.atlassian.com/manage-profile/security/api-tokens";
    private static final String SITE = "ris.tasks.jira.site";

    private JiraConnection() {}

    static String configuredSite() {
        return PropertiesComponent.getInstance().getValue(SITE);
    }

    static WorklogGateway connect(String site) {
        var credentials = PasswordSafe.getInstance().get(credentialsFor(site));
        String token = credentials == null ? null : credentials.getPasswordAsString();
        return token == null || token.isBlank() ? null : JiraWorklogs.connect(site, credentials.getUserName(), token);
    }

    static boolean configure(Project project) {
        var properties = PropertiesComponent.getInstance();
        String current = properties.getValue(SITE, "");
        var safe = PasswordSafe.getInstance();
        var progress = ProgressManager.getInstance();
        var existing = progress.runProcessWithProgressSynchronously(
                () -> current.isBlank() ? null : safe.get(credentialsFor(current)), "Načítavam Jira pripojenie", false, project);
        JTextField url = new JTextField(current, 30);
        JTextField email = new JTextField(existing == null ? "" : existing.getUserName(), 30);
        JPasswordField token = new JPasswordField(30);
        String savedToken = existing == null ? null : existing.getPasswordAsString();
        boolean hasSavedToken = savedToken != null && !savedToken.isBlank();
        if (hasSavedToken) {
            token.putClientProperty("JTextField.placeholderText", "Uložený token ponecháš prázdnym poľom");
        }
        JButton createToken = new JButton("Vytvoriť API token ↗");
        createToken.setToolTipText("Otvoriť správu tokenov v Atlassian účte");
        createToken.addActionListener(event -> BrowserUtil.browse(TOKEN_URL));
        String tokenStatus = tokenStatus(safe, hasSavedToken);
        return new FormDialog(project, "Pripojenie k Jira Cloud", "Uložiť", FormDialog.fields("Jira URL", url, "E-mail", email,
                "API token", token, "", createToken, "Stav", new JBLabel(tokenStatus))) {
            @Override
            protected ValidationInfo doValidate() {
                return validateConnection(url, email, token, current, existing, hasSavedToken);
            }

            @Override
            protected void doOKAction() {
                String site = JiraWorklogs.site(url.getText());
                char[] secret = token.getPassword();
                try {
                    String replacement = new String(secret).strip();
                    if (!replacement.isEmpty()) {
                        String account = email.getText().strip();
                        boolean stored = persistToken(safe, progress, project, credentialsFor(site), account, replacement);
                        if (!stored) {
                            Messages.showErrorDialog(project,
                                    "Password Safe nepotvrdil trvalé uloženie. Skontroluj nastavenie hesiel v IDEA.",
                                    "Jira Worklog Tracker");
                            return;
                        }
                    }
                    properties.setValue(SITE, site);
                } finally {
                    Arrays.fill(secret, '\0');
                    token.setText("");
                }
                super.doOKAction();
            }
        }.showAndGet();
    }

    private static String tokenStatus(PasswordSafe safe, boolean hasSavedToken) {
        if (safe.isMemoryOnly()) {
            return "Password Safe ukladá iba do pamäte";
        }
        return hasSavedToken ? "Token načítaný z Password Safe" : "Token chýba";
    }

    private static ValidationInfo validateConnection(JTextField url, JTextField email, JPasswordField token,
                                                     String current, Credentials existing, boolean hasSavedToken) {
        String site;
        try {
            site = JiraWorklogs.site(url.getText());
        } catch (IllegalArgumentException _) {
            return new ValidationInfo("Zadaj HTTPS adresu *.atlassian.net.", url);
        }
        if (!email.getText().strip().matches("[^\\s:@]+@[^\\s:@]+")) {
            return new ValidationInfo("Zadaj e-mail účtu Jira.", email);
        }
        char[] secret = token.getPassword();
        try {
            boolean sameConnection = hasSavedToken && site.equals(current)
                    && email.getText().strip().equalsIgnoreCase(existing.getUserName());
            if (new String(secret).isBlank() && !sameConnection) {
                return new ValidationInfo("Zadaj API token pre tento účet a Jira URL.", token);
            }
            return null;
        } finally {
            Arrays.fill(secret, '\0');
        }
    }

    private static boolean persistToken(PasswordSafe safe, ProgressManager progress, Project project,
                                        CredentialAttributes attributes, String account, String token) {
        return progress.runProcessWithProgressSynchronously(() -> {
            if (safe.isMemoryOnly()) {
                return false;
            }
            safe.set(attributes, new Credentials(account, token));
            var saved = safe.get(attributes);
            return saved != null && account.equalsIgnoreCase(saved.getUserName())
                    && token.equals(saved.getPasswordAsString())
                    && !safe.isPasswordStoredOnlyInMemory(attributes, saved);
        }, "Ukladám Jira token", false, project);
    }

    private static CredentialAttributes credentialsFor(String site) {
        return new CredentialAttributes("RIS Tasks Jira " + site);
    }
}
