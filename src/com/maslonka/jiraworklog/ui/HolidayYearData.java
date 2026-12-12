package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.NagerHoliday;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

record HolidayYearData(Map<LocalDate, List<NagerHoliday>> days) {
    List<NagerHoliday> at(LocalDate date) { return days.getOrDefault(date, List.of()); }
}
