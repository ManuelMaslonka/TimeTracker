package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetHolidays {
    private final TimesheetSession session;
    private final Runnable updated = this::repaint;

    TimesheetHolidays(TimesheetSession session) { this.session = session; }

    void load(boolean force) {
        years(session.period.current()).forEach(year -> HolidayDownloads.request(year, force, updated));
        repaint();
    }

    void repaint() {
        session.controls.capacity.refresh();
        session.view.table.getTableHeader().repaint();
        session.view.timeline.refreshHolidayHeaders();
    }

    static String status(WorklogPeriod period) {
        var years = years(period).toList();
        if (years.stream().anyMatch(HolidayDownloads::loading)) return text("capacity.calendar.loading");
        if (years.stream().anyMatch(year -> HolidayDownloads.failed(year) && year.cached() != null)) {
            return text("capacity.calendar.cached");
        }
        if (years.stream().anyMatch(year -> year.cached() == null)) return text("capacity.calendar.missing");
        return "";
    }

    private static Stream<HolidayYear> years(WorklogPeriod period) {
        String country = WorkCapacitySettings.country();
        if (country.isEmpty()) return Stream.empty();
        return IntStream.rangeClosed(period.start().getYear(), period.end().minusDays(1).getYear())
                .mapToObj(year -> new HolidayYear(country, year));
    }
}
