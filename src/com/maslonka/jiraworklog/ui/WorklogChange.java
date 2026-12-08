package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway;
import java.io.IOException;

interface WorklogChange {
    void apply(WorklogGateway jira) throws IOException, InterruptedException;
}
