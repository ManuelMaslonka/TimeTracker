package com.maslonka.jiraworklog.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record WorklogEntry(String id, OffsetDateTime started, WorklogDuration duration) {
    public LocalDate day() {
        return started.atZoneSameInstant(WorklogPeriod.ZONE).toLocalDate();
    }
}
