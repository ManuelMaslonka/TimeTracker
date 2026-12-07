package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

enum IssueDetailPlacement {
    AUTO("issue.layout.auto"), RIGHT("issue.layout.right"), BELOW("issue.layout.below");

    private final String label;
    IssueDetailPlacement(String label) { this.label = label; }
    @Override public String toString() { return text(label); }
}
