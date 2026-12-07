package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import java.time.LocalDate;
import java.time.LocalTime;

final class WorklogTimeParsing {
    private WorklogTimeParsing() {}

    static WorklogInterval interval(WorklogTimeInputs fields) {
        var start = start(fields);
        if (fields.usesEnd()) {
            String endInput = fields.until.getText().strip();
            if ("24:00".equals(endInput)) {
                return WorklogInterval.until(start, LocalDate.parse(fields.date.getText().strip()).plusDays(1).atStartOfDay());
            }
            var endTime = LocalTime.parse(endInput);
            if (fields.reference != null && start.equals(fields.reference.start())
                    && endTime.equals(start.atZoneSameInstant(WorklogPeriod.ZONE)
                    .plusSeconds(fields.reference.duration().seconds()).toLocalTime())) {
                return new WorklogInterval(start, fields.reference.duration());
            }
            return WorklogInterval.until(start, endTime);
        }
        return new WorklogInterval(start, WorklogDuration.parse(fields.duration.getText()));
    }

    static java.time.OffsetDateTime start(WorklogTimeInputs fields) {
        return WorklogInterval.resolve(LocalDate.parse(fields.date.getText().strip())
                .atTime(LocalTime.parse(fields.from.getText().strip())), fields.reference == null ? null : fields.reference.start());
    }

}
