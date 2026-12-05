package com.maslonka.jiraworklog.application;

import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.io.IOException;
import java.util.List;

public interface WorklogGateway {
    WorklogReport report(WorklogPeriod period) throws IOException, InterruptedException;

    void add(String key, WorklogInterval interval) throws IOException, InterruptedException;

    void update(String key, WorklogEntry entry, WorklogInterval interval) throws IOException, InterruptedException;

    void delete(String key, WorklogEntry entry) throws IOException, InterruptedException;
    List<IssueMatch> findIssues(String query) throws IOException, InterruptedException;

    record IssueMatch(String key, String summary) {
        @Override public String toString() { return key + " · " + summary; }
    }
}
