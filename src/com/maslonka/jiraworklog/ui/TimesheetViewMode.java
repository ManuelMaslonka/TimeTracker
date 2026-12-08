package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

enum TimesheetViewMode {
    TABLE("table"), TIMELINE("timeline");

    private final String label;
    TimesheetViewMode(String label) { this.label = label; }
    @Override public String toString() { return text(label); }
}
