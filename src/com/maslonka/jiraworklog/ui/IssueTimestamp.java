package com.maslonka.jiraworklog.ui;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

final class IssueTimestamp {
    private static final Pattern COMPACT_OFFSET = Pattern.compile("([+-]\\d{2})(\\d{2})$");
    private static final DateTimeFormatter US = DateTimeFormatter.ofPattern("M/d/uuuu, h:mm a", Locale.US);
    private static final DateTimeFormatter EUROPE = DateTimeFormatter.ofPattern("d. M. uuuu, HH:mm", Locale.ROOT);

    private IssueTimestamp() {}

    static java.time.Instant instant(String timestamp) {
        try {
            return parse(timestamp).toInstant();
        } catch (DateTimeParseException _) {
            return null;
        }
    }

    private static OffsetDateTime parse(String timestamp) {
        return OffsetDateTime.parse(COMPACT_OFFSET.matcher(timestamp).replaceFirst("$1:$2"));
    }

    static String format(String timestamp, Locale locale) {
        try {
            var date = parse(timestamp);
            return ("en".equals(locale.getLanguage()) ? US : EUROPE).format(date);
        } catch (DateTimeParseException _) {
            return timestamp;
        }
    }
}
