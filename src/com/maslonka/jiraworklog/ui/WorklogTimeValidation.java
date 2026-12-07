package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ui.ValidationInfo;

import java.time.DateTimeException;
import java.time.LocalDate;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTimeValidation {
    private WorklogTimeValidation() {}

    static ValidationInfo validate(WorklogTimeInputs fields) {
        try {
            LocalDate.parse(fields.date.getText().strip());
        } catch (DateTimeException _) {
            return new ValidationInfo(text("enter.a.date.as.yyyy.mm.dd"), fields.date);
        }
        try {
            WorklogTimeParsing.start(fields);
        } catch (DateTimeException _) {
            return new ValidationInfo(text("enter.a.start.time.as.hh.mm"), fields.from);
        } catch (IllegalArgumentException ex) {
            return new ValidationInfo(ex.getMessage(), fields.from);
        }
        try {
            WorklogTimeParsing.interval(fields);
            return null;
        } catch (DateTimeException _) {
            return new ValidationInfo(text("enter.an.end.time.as.hh.mm"), fields.until);
        } catch (IllegalArgumentException ex) {
            return new ValidationInfo(ex.getMessage(), fields.usesEnd() ? fields.until : fields.duration);
        }
    }

}
