package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.maslonka.jiraworklog.domain.DayOff;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

final class DaysOffStorage {
    private static final String KEY = "jiraWorklog.capacity.daysOff";
    private static final String LEGACY = "jiraWorklog.capacity.holidays";

    private DaysOffStorage() {}

    static List<DayOff> load() {
        if (ApplicationManager.getApplication() == null) return List.of();
        var settings = PropertiesComponent.getInstance();
        String records = settings.getValue(KEY);
        if (records == null) return settings.getValue(LEGACY, "").lines().filter(line -> !line.isBlank())
                .map(line -> new DayOff(LocalDate.parse(line.strip()), DayOff.Kind.HOLIDAY, DayOff.Length.FULL, 0)).toList();
        return records.lines().map(DaysOffStorage::decode).toList();
    }

    static void save(List<DayOff> days) {
        var settings = PropertiesComponent.getInstance();
        settings.setValue(KEY, days.stream().map(day -> day.date() + "|" + day.kind() + "|" + day.length()
                + "|" + day.customMinutes()).collect(Collectors.joining("\n")), "");
        settings.unsetValue(LEGACY);
    }

    private static DayOff decode(String row) {
        var parts = row.split("\\|");
        return new DayOff(LocalDate.parse(parts[0]), DayOff.Kind.valueOf(parts[1]), DayOff.Length.valueOf(parts[2]),
                Integer.parseInt(parts[3]));
    }
}
