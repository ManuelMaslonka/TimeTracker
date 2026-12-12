package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JPanel;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class DayOffManager {
    private DayOffManager() {}

    static boolean edit(Project project, LocalDate day) {
        var entries = DaysOffStorage.load().stream().filter(entry -> entry.date().equals(day)).toList();
        String holiday = HolidayLabels.name(day);
        if (entries.isEmpty() && holiday == null) {
            var entry = DayOffDialog.edit(project, null, day);
            if (entry == null) return false;
            var updated = new ArrayList<>(DaysOffStorage.load());
            updated.add(entry);
            DaysOffStorage.save(updated);
            return true;
        }
        var picker = new DaysOffPicker(project, entries, day);
        var panel = new JPanel(new BorderLayout(0, JBUI.scale(8)));
        if (holiday != null) panel.add(new JBLabel(holiday), BorderLayout.NORTH);
        panel.add(picker, BorderLayout.CENTER);
        var dialog = new FormDialog(project, text("capacity.holidays") + " · " + DayOffLabels.date(day), text("apply"), panel) {};
        if (!dialog.showAndGet()) return false;
        var updated = new ArrayList<>(DaysOffStorage.load());
        updated.removeIf(entry -> entry.date().equals(day));
        updated.addAll(picker.entries());
        DaysOffStorage.save(updated);
        return true;
    }
}
