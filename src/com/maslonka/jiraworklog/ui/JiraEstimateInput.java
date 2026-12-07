package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;

final class JiraEstimateInput {
    private JiraEstimateInput() {}

    static String changedValue(String input, String previous) {
        String value = input.strip();
        if (value.isBlank() || value.equals(previous)) return null;
        if (value.matches("(?i)0\\s*[hm]")) return "0m";
        return WorklogDuration.parse(value).seconds() / 60 + "m";
    }

    static String display(Long seconds) {
        return seconds == null || seconds < 0 ? "" : new WorklogDuration(seconds).exact();
    }

}
