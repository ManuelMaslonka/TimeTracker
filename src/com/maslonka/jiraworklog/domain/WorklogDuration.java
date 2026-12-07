package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public record WorklogDuration(long seconds) {
    public WorklogDuration {
        if (seconds < 0) {
            throw new IllegalArgumentException(text("duration.cannot.be.negative"));
        }
    }

    public static WorklogDuration parse(String text) {
        return WorklogDurationParser.parse(text);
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
