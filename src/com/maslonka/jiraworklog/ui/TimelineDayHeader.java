package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorkCapacity;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** The date with its hours above a day of the timeline. */
final class TimelineDayHeader extends JPanel {
    private final LocalDate day;
    private final JLabel date = new JLabel();
    private final JLabel total = new JLabel();
    private final JLabel credit = new JLabel();
    private final JLabel note = new JLabel();
    private final JLabel calendar = new JLabel(Look.icon("calendar"));
    private transient WorkCapacity.Balance balance;

    TimelineDayHeader(LocalDate day, long logged) {
        super(null);
        this.day = day;
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, TimelineColors.GRID));
        date.setText(DateTimeFormatter.ofPattern("EEE d", Texts.locale()).format(day));
        for (var label : new JLabel[]{date, total}) {
            label.setForeground(day.equals(LocalDate.now(WorklogPeriod.ZONE)) ? Look.KEY : Look.TEXT);
            label.setFont(label.getFont().deriveFont(Font.BOLD));
        }
        for (var label : new JLabel[]{credit, note}) {
            label.setForeground(WorklogDayMarker.TEXT);
            label.setFont(label.getFont().deriveFont(label == credit ? Font.BOLD : Font.PLAIN, label.getFont().getSize2D() * .77f));
        }
        for (var label : new JLabel[]{date, total, credit, note, calendar}) add(label);
        show(logged);
    }

    void show(long logged) {
        balance = TimesheetTotals.forDay(day, logged);
        total.setText(TimesheetTotals.duration(balance.logged()));
        credit.setText(balance.credited() == 0 ? "" : "+ " + TimesheetTotals.duration(balance.credited()));
        String breakdown = TimesheetTotals.breakdown(balance);
        var marker = WorklogDayMarker.at(day);
        boolean weekend = day.getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue();
        setBackground(marker.background(weekend ? TimelineColors.WEEKEND : TimelineColors.PANEL));
        note.setText(marker.text());
        String hint = marker.text().isEmpty() ? Texts.text("capacity.holidays") : marker.text();
        for (var label : new JLabel[]{date, note, calendar}) label.setToolTipText(hint);
        for (var label : new JLabel[]{total, credit}) label.setToolTipText(breakdown.isEmpty() ? hint : breakdown);
        setToolTipText(hint);
        revalidate();
        repaint();
    }

    @Override public void doLayout() {
        int left = JBUI.scale(8);
        int width = Math.max(0, getWidth() - 2 * left);
        int icon = calendar.getPreferredSize().width;
        date.setBounds(left, JBUI.scale(11), Math.max(0, width - icon), JBUI.scale(20));
        calendar.setBounds(left + width - icon, JBUI.scale(11), icon, JBUI.scale(20));
        int hours = Math.min(width, total.getPreferredSize().width);
        total.setBounds(left, JBUI.scale(33), hours, JBUI.scale(20));
        credit.setBounds(left + hours + JBUI.scale(4), JBUI.scale(33), Math.max(0, width - hours - JBUI.scale(4)), JBUI.scale(20));
        note.setBounds(left, JBUI.scale(53), width, JBUI.scale(16));
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (!note.getText().isEmpty()) return;
        int left = JBUI.scale(8);
        double ratio = balance.target() == 0 ? 0 : (double) balance.accounted() / balance.target();
        Look.bar(graphics, left, JBUI.scale(57), Math.max(0, getWidth() - 2 * left), JBUI.scale(3), ratio,
                ratio >= 1 ? Look.GREEN : Look.AMBER);
    }
}
