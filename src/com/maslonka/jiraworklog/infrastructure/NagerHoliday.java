package com.maslonka.jiraworklog.infrastructure;

import java.util.List;

public record NagerHoliday(String date, String localName, String name, String countryCode,
                           boolean global, List<String> types) {
    public boolean dayOff() { return global && types.contains("Public"); }
}
