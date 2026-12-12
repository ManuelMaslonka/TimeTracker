package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.NagerHoliday;
import com.maslonka.jiraworklog.infrastructure.NagerHolidayClient;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

// All state and cache updates are owned by the EDT.
final class HolidayDownloads {
    private static final HashMap<HolidayYear, List<Runnable>> ACTIVE = new HashMap<>();
    private static final HashSet<HolidayYear> FAILED = new HashSet<>();

    private HolidayDownloads() {}

    static boolean failed(HolidayYear key) { return FAILED.contains(key); }
    static boolean loading(HolidayYear key) { return ACTIVE.containsKey(key); }

    static void request(HolidayYear key, boolean force, Runnable update) {
        if (loading(key)) {
            var listeners = ACTIVE.get(key);
            if (!listeners.contains(update)) listeners.add(update);
            return;
        }
        if (!force && (key.cached() != null || failed(key))) return;
        FAILED.remove(key);
        ACTIVE.put(key, new ArrayList<>(List.of(update)));
        NagerHolidayClient.fetch(key.country(), key.year()).whenComplete((holidays, error) ->
                SwingUtilities.invokeLater(() -> finish(key, holidays, error)));
    }

    private static void finish(HolidayYear key, List<NagerHoliday> holidays, Throwable error) {
        var listeners = ACTIVE.remove(key);
        if (error == null) key.save(holidays);
        else FAILED.add(key);
        listeners.forEach(Runnable::run);
    }
}
