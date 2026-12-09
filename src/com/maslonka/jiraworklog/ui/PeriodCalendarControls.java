package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.IntConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class PeriodCalendarControls {
    private PeriodCalendarControls() {}

    static JPanel header(JLabel month, IntConsumer navigate) {
        var header = new JPanel(new BorderLayout());
        header.add(navigation("‹", text("previous.month"), () -> navigate.accept(-1)), BorderLayout.WEST);
        header.add(month, BorderLayout.CENTER);
        header.add(navigation("›", text("next.month"), () -> navigate.accept(1)), BorderLayout.EAST);
        return header;
    }

    static JPanel footer(JLabel date, WorklogPeriod.Mode mode, Runnable resetPeriod) {
        var reset = PluginButtons.button(text(mode == WorklogPeriod.Mode.WEEK ? "this.week" : "this.month"));
        reset.addActionListener(_ -> resetPeriod.run());
        var footer = new JPanel(new FlowLayout(FlowLayout.LEADING, JBUI.scale(7), 0));
        footer.add(reset);
        footer.add(date);
        return footer;
    }

    private static JButton navigation(String text, String description, Runnable navigate) {
        JButton button = PluginButtons.button(text);
        button.setToolTipText(description);
        button.getAccessibleContext().setAccessibleName(description);
        button.addActionListener(_ -> navigate.run());
        return button;
    }

}
