package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.domain.DayOff;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.function.Function;
import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class DayOffDialog {
    private DayOffDialog() {}

    static DayOff edit(Project project, DayOff initial, java.time.LocalDate fixedDate) {
        var date = initial == null ? TimesheetPeriod.today() : initial.date();
        var calendar = fixedDate == null ? new PeriodCalendar(date, "capacity.day.today", TimesheetPeriod::today) : null;
        var kind = picker(DayOff.Kind.values(), DayOffLabels::kind);
        var length = picker(DayOff.Length.values(), DayOffLabels::length);
        kind.setSelectedItem(initial == null ? DayOff.Kind.VACATION : initial.kind());
        length.setSelectedItem(initial == null ? DayOff.Length.FULL : initial.length());
        var hours = CapacityHours.spinner(initial != null && initial.customMinutes() > 0 ? initial.customMinutes() : 60);
        Runnable update = () -> hours.setEnabled(length.getSelectedItem() == DayOff.Length.CUSTOM);
        length.addActionListener(_ -> update.run());
        update.run();
        var fields = new JPanel(new BorderLayout());
        if (calendar != null) fields.add(calendar, BorderLayout.CENTER);
        fields.add(FormDialog.fields(text("dashboard.type"), kind, text("duration"), length,
                text("capacity.leave.hours"), hours), BorderLayout.SOUTH);
        String title = text(initial == null ? "capacity.day.add" : "edit");
        if (fixedDate != null) title += " · " + DayOffLabels.date(fixedDate);
        var dialog = new FormDialog(project, title, text("apply"), fields) {
            @Override protected ValidationInfo doValidate() {
                if (!hours.isEnabled()) return null;
                try { if (CapacityHours.minutes(hours) > 0) return null; }
                catch (java.text.ParseException ignored) { /* validation shown below */ }
                return new ValidationInfo(text("capacity.leave.invalid"), hours);
            }
        };
        return dialog.showAndGet() ? new DayOff(calendar == null ? fixedDate : calendar.selected(), (DayOff.Kind) kind.getSelectedItem(),
                (DayOff.Length) length.getSelectedItem(), hours.isEnabled() ? CapacityHours.minutesValue(hours) : 0) : null;
    }

    @SuppressWarnings("unchecked")
    private static <T> JComboBox<T> picker(T[] values, Function<T, String> label) {
        var picker = new JComboBox<>(values);
        picker.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? "" : label.apply((T) value), index, selected, focus);
            }
        });
        return picker;
    }
}
