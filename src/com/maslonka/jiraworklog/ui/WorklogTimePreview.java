package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import java.time.DateTimeException;
import java.util.function.Supplier;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTimePreview {
    private final WorklogTimeInputs fields;
    private final Supplier<WorklogInterval> current;
    private boolean refreshing;

    WorklogTimePreview(WorklogTimeInputs fields, Supplier<WorklogInterval> current) {
        this.fields = fields;
        this.current = current;
    }

    void scheduleRefresh() {
        if (!refreshing) {
            javax.swing.SwingUtilities.invokeLater(this::refresh);
        }
    }

    void refresh() {
        refreshing = true;
        try {
            boolean endMode = fields.usesEnd();
            fields.until.setEditable(endMode);
            fields.duration.setEditable(!endMode);
            try {
                var interval = current.get();
                var start = interval.start().atZoneSameInstant(WorklogPeriod.ZONE);
                var end = start.plusSeconds(interval.duration().seconds());
                var preview = endMode ? fields.duration : fields.until;
                String value = endMode ? interval.duration().exact() : end.toLocalTime().toString();
                if (!value.equals(preview.getText())) {
                    preview.setText(value);
                }
                fields.rollover.setText(end.toLocalDate().equals(start.toLocalDate()) ? "" : text("ends") + " " + end.toLocalDate());
            } catch (DateTimeException | IllegalArgumentException _) {
                fields.rollover.setText("");
            }
        } finally {
            refreshing = false;
        }
    }
}
