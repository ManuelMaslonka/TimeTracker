package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;

final class WorklogTimeFields {
    private final JTextField date;
    private final JTextField from;
    private final JTextField until;
    private final JTextField duration;
    private final JBLabel rollover = new JBLabel();
    private final JComboBox<String> mode = new JComboBox<>(new String[]{"Trvanie", "Od – do"});
    private final WorklogInterval reference;
    private boolean refreshing;

    WorklogTimeFields(LocalDate day, WorklogEntry entry, LocalTime start, String end, WorklogInterval proposal) {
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
        duration.putClientProperty("JTextField.placeholderText", "napr. 1h 30m");
        if (end != null || (reference != null && reference.duration().seconds() % 60 != 0)) {
            mode.setSelectedIndex(1);
        }

        mode.addActionListener(event -> refresh());
        var changes = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { scheduleRefresh(); }
            @Override public void removeUpdate(DocumentEvent event) { scheduleRefresh(); }
            @Override public void changedUpdate(DocumentEvent event) { scheduleRefresh(); }
        };
        for (var field : java.util.List.of(date, from, until, duration)) {
            field.getDocument().addDocumentListener(changes);
        }
        refresh();
    }

    JPanel form(JPanel issue) {
        return FormDialog.fields("Ticket", issue, "Dátum (RRRR-MM-DD)", date, "Od (HH:mm)", from,
                "Zadať podľa", mode, "Do (HH:mm)", until, "Trvanie", duration, "", rollover);
    }

    ValidationInfo validateFields() {
        try {
            LocalDate.parse(date.getText().strip());
        } catch (DateTimeException _) {
            return new ValidationInfo("Zadaj dátum vo formáte RRRR-MM-DD.", date);
        }
        try {
            start();
        } catch (DateTimeException _) {
            return new ValidationInfo("Zadaj čas začiatku vo formáte HH:mm.", from);
        } catch (IllegalArgumentException ex) {
            return new ValidationInfo(ex.getMessage(), from);
        }
        try {
            interval();
            return null;
        } catch (DateTimeException _) {
            return new ValidationInfo("Zadaj čas konca vo formáte HH:mm.", until);
        } catch (IllegalArgumentException ex) {
            return new ValidationInfo(ex.getMessage(), usesEnd() ? until : duration);
        }
    }

    WorklogInterval interval() {
        var start = start();
        if (usesEnd()) {
            String endInput = until.getText().strip();
            if ("24:00".equals(endInput)) {
                return WorklogInterval.until(start, LocalDate.parse(date.getText().strip()).plusDays(1).atStartOfDay());
            }
            var endTime = LocalTime.parse(endInput);
            if (reference != null && start.equals(reference.start())
                    && endTime.equals(start.atZoneSameInstant(WorklogPeriod.ZONE)
                    .plusSeconds(reference.duration().seconds()).toLocalTime())) {
                return new WorklogInterval(start, reference.duration());
            }
            return WorklogInterval.until(start, endTime);
        }
        return new WorklogInterval(start, WorklogDuration.parse(duration.getText()));
    }

    private java.time.OffsetDateTime start() {
        return WorklogInterval.resolve(LocalDate.parse(date.getText().strip())
                .atTime(LocalTime.parse(from.getText().strip())), reference == null ? null : reference.start());
    }

    private boolean usesEnd() { return mode.getSelectedIndex() == 1; }

    private void scheduleRefresh() {
        if (!refreshing) {
            javax.swing.SwingUtilities.invokeLater(this::refresh);
        }
    }

    private void refresh() {
        refreshing = true;
        try {
            boolean endMode = usesEnd();
            until.setEditable(endMode);
            duration.setEditable(!endMode);
            try {
                var interval = interval();
                var start = interval.start().atZoneSameInstant(WorklogPeriod.ZONE);
                var end = start.plusSeconds(interval.duration().seconds());
                var preview = endMode ? duration : until;
                String value = endMode ? interval.duration().exact() : end.toLocalTime().toString();
                if (!value.equals(preview.getText())) {
                    preview.setText(value);
                }
                rollover.setText(end.toLocalDate().equals(start.toLocalDate()) ? "" : "Koniec: " + end.toLocalDate());
            } catch (DateTimeException | IllegalArgumentException _) {
                rollover.setText("");
            }
        } finally {
            refreshing = false;
        }
    }
}
