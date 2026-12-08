package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import java.io.IOException;

public final class JiraHttpFailure extends IOException {
    private final int statusCode;

    JiraHttpFailure(int statusCode) {
        super(text("jira.http") + " " + statusCode + ".");
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }
    static void check(int status) throws JiraHttpFailure {
        if (status < 200 || status >= 300) throw new JiraHttpFailure(status);
    }
}
