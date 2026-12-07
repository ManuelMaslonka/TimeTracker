package com.maslonka.jiraworklog.ui;

import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraConnectionDialog {
    private JiraConnectionDialog() {}

    static boolean open(Project project, PropertiesComponent properties, String siteKey) {
        String current = properties.getValue(siteKey, "");
        var safe = PasswordSafe.getInstance();
        var existing = JiraTokenStorage.existing(project, safe, current);
        var form = new JiraConnectionFields(current, existing, safe);
        return new FormDialog(project, text("connect.to.jira.cloud"), text("save"), form.panel()) {
            @Override
            protected ValidationInfo doValidate() {
                return form.validateFields();
            }

            @Override
            protected void doOKAction() {
                var site = form.site();
                if (JiraConnectionSave.save(project, safe, form, site)) {
                    properties.setValue(siteKey, site);
                    super.doOKAction();
                }
            }
        }.showAndGet();
    }

}
