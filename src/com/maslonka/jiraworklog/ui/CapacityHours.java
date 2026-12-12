package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.i18n.Texts;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

final class CapacityHours {
    private CapacityHours() {}

    static JSpinner spinner(int minutes) {
        var hours = new JSpinner(new SpinnerNumberModel(minutes / 60.0, 0.0, 24.0, 0.25));
        var editor = new JSpinner.NumberEditor(hours, "0.####");
        editor.getFormat().setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Texts.locale()));
        editor.getTextField().setValue(hours.getValue());
        hours.setEditor(editor);
        return hours;
    }

    static int minutes(JSpinner hours) throws ParseException {
        hours.commitEdit();
        return minutesValue(hours);
    }

    static int minutesValue(JSpinner hours) {
        return (int) Math.round(((Number) hours.getValue()).doubleValue() * 60);
    }
}
