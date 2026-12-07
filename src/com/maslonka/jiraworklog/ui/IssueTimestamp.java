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

    static String format(String timestamp, Locale locale) {
        try {
            var date = OffsetDateTime.parse(COMPACT_OFFSET.matcher(timestamp).replaceFirst("$1:$2"));
            return ("en".equals(locale.getLanguage()) ? US : EUROPE).format(date);
        } catch (DateTimeParseException _) {
            return timestamp;
        }
    }
}
