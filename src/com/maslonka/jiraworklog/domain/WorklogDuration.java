package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.regex.Pattern;

public record WorklogDuration(long seconds) {
    private static final Pattern HOURS = Pattern.compile("(?i)(\\d+)\\s*h(?:\\s*(\\d+)\\s*m)?");
    private static final Pattern MINUTES = Pattern.compile("(?i)(\\d+)\\s*m");

    public WorklogDuration {
        if (seconds < 0) {
            throw new IllegalArgumentException(text("duration.cannot.be.negative"));
        }
    }

    public static WorklogDuration parse(String text) {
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

    public String decimalHours() {
        if (seconds == 0) {
            return "";
        }
        return BigDecimal.valueOf(seconds)
                .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString() + "h";
    }

    public String exact() {
        long hours = seconds / 3600;
        long minutes = seconds / 60 % 60;
        long remainder = seconds % 60;
        var parts = new ArrayList<String>(3);
        if (hours > 0) {
            parts.add(hours + "h");
        }
        if (minutes > 0) {
            parts.add(minutes + "m");
        }
        if (remainder > 0) {
            parts.add(remainder + "s");
        }
        return String.join(" ", parts);
    }

}
