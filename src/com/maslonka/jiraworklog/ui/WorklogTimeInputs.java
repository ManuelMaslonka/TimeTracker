package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTimeInputs {
    final JTextField date;
    final JTextField from;
    final JTextField until;
    final JTextField duration;
    final JBLabel rollover = new JBLabel();
    final JComboBox<String> mode = new JComboBox<>(new String[]{text("duration"), text("start.and.end")});
    final WorklogInterval reference;

    WorklogTimeInputs(LocalDate day, WorklogEntry entry, LocalTime start, String end, WorklogInterval proposal) {
        if (proposal != null) {
            reference = proposal;
        } else if (entry != null) {
            reference = new WorklogInterval(entry.started(), entry.duration());
        } else {
            reference = null;
        }
        var existing = reference == null ? null : reference.start().atZoneSameInstant(WorklogPeriod.ZONE);
        date = new JTextField(day.toString(), 20);
        date.setEditable(entry == null);
        from = new JTextField(existing == null ? start.toString() : existing.toLocalTime().toString(), 20);
        String endValue = "";
        if (existing != null) {
            endValue = existing.plusSeconds(reference.duration().seconds()).toLocalTime().toString();
        } else if (end != null) {
            endValue = end;
        }
        until = new JTextField(endValue, 20);
        duration = new JTextField(reference == null ? "" : reference.duration().exact(), 20);
        duration.putClientProperty("JTextField.placeholderText", text("e.g.1h.30m"));
        if (end != null || (reference != null && reference.duration().seconds() % 60 != 0)) {
            mode.setSelectedIndex(1);
        }

    }

    boolean usesEnd() { return mode.getSelectedIndex() == 1; }
}
