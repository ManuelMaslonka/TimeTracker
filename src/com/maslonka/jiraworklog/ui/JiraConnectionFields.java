package com.maslonka.jiraworklog.ui;

import com.intellij.credentialStore.Credentials;
import com.intellij.ide.BrowserUtil;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;

import javax.swing.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraConnectionFields {
    private static final String TOKEN_URL = "https://id.atlassian.com/manage-profile/security/api-tokens";
    private final String current;
    private final Credentials existing;
    private final boolean hasSavedToken;
    private final JTextField url;
    private final JTextField email;
    private final JPasswordField token;
    private final JPanel panel;

    JiraConnectionFields(String current, Credentials existing, PasswordSafe safe) {
        this.current = current;
        this.existing = existing;
        url = new JTextField(current, 30);
        email = new JTextField(existing == null ? "" : existing.getUserName(), 30);
        token = new JPasswordField(30);
        String savedToken = existing == null ? null : existing.getPasswordAsString();
        hasSavedToken = savedToken != null && !savedToken.isBlank();
        if (hasSavedToken) {
            token.putClientProperty("JTextField.placeholderText", text("leave.blank.to.keep.the.saved.token"));
        }
        JButton createToken = PluginButtons.button(text("create.api.token"));
        createToken.setToolTipText(text("open.api.token.settings.in.your.atlassian.account"));
        createToken.addActionListener(_ -> BrowserUtil.browse(TOKEN_URL));
        panel = FormDialog.fields("Jira URL", url, "E-mail", email,
                "API token", token, "", createToken, text("status"), new JBLabel(JiraTokenStorage.tokenStatus(safe, hasSavedToken)));
    }

    JPanel panel() { return panel; }
    String site() { return JiraWorklogs.site(url.getText()); }
    String account() { return email.getText().strip(); }
    char[] password() { return token.getPassword(); }
    void clearPassword() { token.setText(""); }

    ValidationInfo validateFields() {
        return JiraConnectionValidation.validate(url, email, token, current, existing, hasSavedToken);
    }
}
