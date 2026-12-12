package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import java.awt.BorderLayout;
import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorkCapacityDialog {
    private WorkCapacityDialog() {}

    static boolean edit(Project project) {
        var hours = CapacityHours.spinner(WorkCapacitySettings.dailyMinutes());
        var country = new HolidayCountryPicker(WorkCapacitySettings.country());
        var holidays = new DaysOffPicker(project, DaysOffStorage.load(), null);
        var fields = new JPanel(new BorderLayout(0, JBUI.scale(10)));
        fields.add(FormDialog.fields(text("capacity.daily"), hours, text("capacity.calendar"), country), BorderLayout.NORTH);
        var days = new JPanel(new BorderLayout(0, JBUI.scale(4)));
        days.add(new JBLabel(text("capacity.holidays")), BorderLayout.NORTH);
        days.add(holidays, BorderLayout.CENTER);
        fields.add(days, BorderLayout.CENTER);
        var dialog = new FormDialog(project, text("capacity.title"), text("apply"), fields) {
            @Override protected ValidationInfo doValidate() {
                try { CapacityHours.minutes(hours); }
                catch (java.text.ParseException e) { return new ValidationInfo(text("capacity.invalid.hours"), hours); }
                return null;
            }
        };
        if (!dialog.showAndGet()) return false;
        WorkCapacitySettings.save(CapacityHours.minutesValue(hours), country.country());
        DaysOffStorage.save(holidays.entries());
        return true;
    }
}
