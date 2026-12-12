package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;

final class WorkCapacitySettings {
    private static final String MINUTES = "jiraWorklog.capacity.dailyMinutes";
    private static final String COUNTRY = "jiraWorklog.capacity.country";
    private static final String LEGACY = "jiraWorklog.capacity.slovakCalendar";

    private WorkCapacitySettings() {}

    static String country() {
        if (ApplicationManager.getApplication() == null) return "";
        var settings = PropertiesComponent.getInstance();
        return settings.getValue(COUNTRY, settings.getBoolean(LEGACY, false) ? "SK" : "");
    }

    static int dailyMinutes() {
        return ApplicationManager.getApplication() == null ? 480 : PropertiesComponent.getInstance().getInt(MINUTES, 480);
    }

    static void save(int minutes, String country) {
        var settings = PropertiesComponent.getInstance();
        settings.setValue(MINUTES, minutes, 480);
        settings.setValue(COUNTRY, country, "");
        settings.unsetValue(LEGACY);
    }
}
