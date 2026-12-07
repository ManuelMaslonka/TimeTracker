package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;

import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.time.LocalDate;
import java.time.LocalTime;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTimeFields {
    private final WorklogTimeInputs fields;
    private final WorklogTimePreview preview;

    WorklogTimeFields(LocalDate day, WorklogEntry entry, LocalTime start, String end, WorklogInterval proposal) {
        fields = new WorklogTimeInputs(day, entry, start, end, proposal);
        preview = new WorklogTimePreview(fields, this::interval);
        fields.mode.addActionListener(_ -> preview.refresh());
        var changes = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { preview.scheduleRefresh(); }
            @Override public void removeUpdate(DocumentEvent event) { preview.scheduleRefresh(); }
            @Override public void changedUpdate(DocumentEvent event) { preview.scheduleRefresh(); }
        };
        for (var field : java.util.List.of(fields.date, fields.from, fields.until, fields.duration)) {
            field.getDocument().addDocumentListener(changes);
        }
        preview.refresh();
    }

    JPanel form(JPanel issue) {
        return FormDialog.fields(text("issue"), issue, text("date.yyyy.mm.dd"), fields.date, text("from.hh.mm"), fields.from,
                text("enter.by"), fields.mode, text("to.hh.mm"), fields.until, text("duration"), fields.duration, "", fields.rollover);
    }

    ValidationInfo validateFields() { return WorklogTimeValidation.validate(fields); }
    WorklogInterval interval() { return WorklogTimeParsing.interval(fields); }
}
