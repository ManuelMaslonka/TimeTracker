package com.maslonka.jiraworklog.domain;

import java.util.regex.Pattern;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogDurationParser {
    private WorklogDurationParser() {}

    private static final Pattern HOURS = Pattern.compile("(?i)(\\d+)\\s*h(?:\\s*(\\d+)\\s*m)?");
    private static final Pattern MINUTES = Pattern.compile("(?i)(\\d+)\\s*m");

    static WorklogDuration parse(String text) {
        String input = text.strip();
        var hourMatch = HOURS.matcher(input);
        var minuteMatch = MINUTES.matcher(input);
        try {
            if (hourMatch.matches()) {
                int hours = Integer.parseInt(hourMatch.group(1));
                int minutes = 0;
                if (hourMatch.group(2) != null) {
                    minutes = Integer.parseInt(hourMatch.group(2));
                }
                int total = Math.addExact(Math.multiplyExact(hours, 60), minutes);
                if (total > 0) {
                    return new WorklogDuration(Math.multiplyExact((long) total, 60));
                }
            } else if (minuteMatch.matches()) {
                int minutes = Integer.parseInt(minuteMatch.group(1));
                if (minutes > 0) {
                    return new WorklogDuration(Math.multiplyExact((long) minutes, 60));
                }
            }
        } catch (ArithmeticException | NumberFormatException _) {
            throw new IllegalArgumentException(text("enter.a.positive.duration.e.g.1h.30m.or.45m"));
        }
        throw new IllegalArgumentException(text("enter.a.positive.duration.e.g.1h.30m.or.45m"));
    }

}
