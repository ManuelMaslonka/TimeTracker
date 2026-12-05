package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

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
                () -> current.isBlank() ? null : safe.get(credentialsFor(current)), text("loading.jira.connection"), false, project);
        JTextField url = new JTextField(current, 30);
        JTextField email = new JTextField(existing == null ? "" : existing.getUserName(), 30);
        JPasswordField token = new JPasswordField(30);
        String savedToken = existing == null ? null : existing.getPasswordAsString();
        boolean hasSavedToken = savedToken != null && !savedToken.isBlank();
        if (hasSavedToken) {
            token.putClientProperty("JTextField.placeholderText", text("leave.blank.to.keep.the.saved.token"));
        }
        JButton createToken = new JButton(text("create.api.token"));
        createToken.setToolTipText(text("open.api.token.settings.in.your.atlassian.account"));
        createToken.addActionListener(event -> BrowserUtil.browse(TOKEN_URL));
        String tokenStatus = tokenStatus(safe, hasSavedToken);
        return new FormDialog(project, text("connect.to.jira.cloud"), text("save"), FormDialog.fields("Jira URL", url, "E-mail", email,
                "API token", token, "", createToken, text("status"), new JBLabel(tokenStatus))) {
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
                                    text("password.safe.could.not.confirm.persistent.storage.check.your.ide.password.settings"),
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
            return text("password.safe.is.set.to.memory.only");
        }
        return hasSavedToken ? text("token.loaded.from.password.safe") : text("token.missing");
    }

    private static ValidationInfo validateConnection(JTextField url, JTextField email, JPasswordField token,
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
        }, text("saving.jira.token"), false, project);
    }

    private static CredentialAttributes credentialsFor(String site) {
        return new CredentialAttributes("RIS Tasks Jira " + site);
    }
}
