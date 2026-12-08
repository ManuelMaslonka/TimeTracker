package com.maslonka.jiraworklog.ui;


import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;


final class JiraConnection {
    private static final String SITE = "ris.tasks.jira.site";

    private JiraConnection() {}

    static String configuredSite() {
        return PropertiesComponent.getInstance().getValue(SITE);
    }

    static JiraWorklogs connect(String site) {
        var credentials = PasswordSafe.getInstance().get(credentialsFor(site));
        String token = credentials == null ? null : credentials.getPasswordAsString();
        return token == null || token.isBlank() ? null : JiraWorklogs.connect(site, credentials.getUserName(), token);
    }

    static boolean configure(Project project) {
        return JiraConnectionDialog.open(project, PropertiesComponent.getInstance(), SITE);
    }

    static CredentialAttributes credentialsFor(String site) {
        return new CredentialAttributes("RIS Tasks Jira " + site);
    }

    static JiraWorklogs require(String site) throws java.io.IOException {
        var jira = connect(site);
        if (jira == null) {
            throw new java.io.IOException();
        }
        return jira;
    }
}
