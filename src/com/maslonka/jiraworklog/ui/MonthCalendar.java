package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.time.format.TextStyle;
import java.util.function.Consumer;

final class MonthCalendar extends JPanel {
    private final JPanel days = new JPanel(new Week());
    private final Consumer<LocalDate> select;

    MonthCalendar(Consumer<LocalDate> select) {
        super(new BorderLayout());
        this.select = select;
        var header = new JPanel(new Week());
        header.setBackground(TimelineColors.GRID);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID));
        for (var day : DayOfWeek.values()) {
            var label = new JLabel(day.getDisplayName(TextStyle.SHORT, Texts.locale()));
            label.setOpaque(true);
            label.setBackground(TimelineColors.PANEL);
            label.setForeground(Look.MUTED);
            label.setFont(Look.small(label.getFont()));
            label.setBorder(JBUI.Borders.empty(8, 9));
            header.add(label);
        }
        days.setBackground(TimelineColors.GRID);
        add(header, BorderLayout.NORTH);
        add(days);
    }

    void showReport(WorklogPeriod period, WorklogReport report) {
        days.removeAll();
        var group = new ButtonGroup();
        int offset = period.start().getDayOfWeek().getValue() - 1;
        int count = ((offset + period.days() + 6) / 7) * 7;
        for (int i = 0; i < count; i++) {
            var date = period.start().plusDays(i - offset);
            if (i < offset || i >= offset + period.days()) {
                var blank = new JPanel();
                blank.setBackground(TimelineColors.PANEL);
                days.add(blank);
                continue;
            }
            var cell = new Day(date, report);
            group.add(cell);
            cell.addActionListener(_ -> select.accept(date));
            days.add(cell);
        }
        revalidate();
        repaint();
    }

    /** Unlike a plain grid it leaves no strip at the sides when the width is not divisible by seven. */
    private static final class Week extends GridLayout {
        Week() { super(0, 7, 1, 1); }

        @Override public void layoutContainer(Container parent) {
            super.layoutContainer(parent);
            int width = parent.getWidth() + 1;
            for (int i = 0; i < parent.getComponentCount(); i++) {
                var cell = parent.getComponent(i);
                int left = i % 7 * width / 7;
                cell.setBounds(left, cell.getY(), (i % 7 + 1) * width / 7 - left - 1, cell.getHeight());
            }
        }
    }

    private static final class Day extends JToggleButton {
        private final transient WorklogReport report;
        private final LocalDate date;
        private final long total;
        private final Color base;

        Day(LocalDate date, WorklogReport report) {
            super();
            this.date = date;
            this.report = report;
            total = report.total(date).seconds();
            var marker = WorklogDayMarker.at(date);
            base = !marker.personal().isEmpty() ? TimelineColors.DAY_OFF
                    : date.getDayOfWeek().getValue() > 5 ? TimelineColors.WEEKEND : TimelineColors.SURFACE;
            setLayout(new BorderLayout(0, JBUI.scale(4)));
            setContentAreaFilled(false);
            setBorder(JBUI.Borders.empty(8, 9));
            setPreferredSize(JBUI.size(60, 78));
            var number = new JLabel(String.valueOf(date.getDayOfMonth()));
            number.setFont(Look.small(number.getFont()));
            number.setForeground(date.equals(LocalDate.now(WorklogPeriod.ZONE)) ? Look.KEY : Look.MUTED);
            add(number, BorderLayout.NORTH);
            String duration = total == 0 ? "–" : TimesheetTotals.duration(total);
            var hours = new JLabel(duration);
            hours.setVerticalAlignment(SwingConstants.TOP);
            hours.setForeground(total == 0 ? Look.MUTED : Look.TEXT);
            if (total > 0) hours.setFont(hours.getFont().deriveFont(Font.BOLD, hours.getFont().getSize2D() * 1.15f));
            add(hours);
            getAccessibleContext().setAccessibleName(date + " " + duration);
            setToolTipText(marker.text().isEmpty() ? null : marker.text());
        }

        @Override protected void paintComponent(Graphics g) {
            g.setColor(isSelected() ? Look.SELECTED : getModel().isRollover() ? Look.HOVER : base);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (isSelected() || isFocusOwner()) {
                g.setColor(Look.KEY);
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            }
            if (total == 0) return;
            // Each issue takes the part of the line that it took of the day.
            int left = JBUI.scale(9);
            int width = getWidth() - 2 * left;
            int y = getHeight() - JBUI.scale(20);
            int gap = JBUI.scale(2);
            double x = 0;
            for (var issue : report.issues()) {
                long seconds = issue.total(date).seconds();
                if (seconds == 0) continue;
                double part = (double) width * seconds / total;
                Look.bar(g, left + (int) x, y, Math.max(gap, (int) (x + part) - (int) x - gap), JBUI.scale(4), 1,
                        TimelineIssueTone.forType(issue.type()).edge());
                x += part;
            }
        }
    }
}
