package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogToolbar {
    private WorklogToolbar() {}

    static JPanel create(TimesheetControls controls) {
        var toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(TimelineColors.SURFACE);
        var row = new JPanel(new CommandRow());
        row.setOpaque(false);
        row.setBorder(JBUI.Borders.empty(5, 8));
        controls.interval.setHorizontalAlignment(SwingConstants.CENTER);
        controls.interval.setBorder(JBUI.Borders.empty(0, 12));
        // What a day shows and how many days there are do not depend on each other.
        row.add(choice(controls.view, "week", "timeline"));
        row.add(choice(controls.mode));
        var period = Box.createHorizontalBox();
        for (var part : new JComponent[]{controls.previous, controls.interval, controls.next}) period.add(part);
        row.add(period);
        row.add(controls.today);
        row.add(controls.chooseStart);
        row.add(CommandRow.atEnd(controls.filters.query));
        row.add(controls.filters.project);
        row.add(controls.reload);
        row.add(controls.add);
        toolbar.add(row, BorderLayout.NORTH);
        toolbar.add(controls.capacity, BorderLayout.CENTER);
        toolbar.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent event) {
                boolean narrow = toolbar.getWidth() < JBUI.scale(600);
                controls.filters.query.setColumns(narrow ? 8 : 16);
                controls.capacity.narrow(narrow);
            }
        });
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID));
        return toolbar;
    }

    static JPanel heading(TimesheetControls controls) {
        var heading = new JPanel(new BorderLayout());
        heading.setBackground(TimelineColors.SURFACE);
        heading.setBorder(JBUI.Borders.empty(6, 14, 5, 14));
        var title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() * 1.08f));
        title.setForeground(Look.TEXT);
        Runnable update = () -> title.setText(text(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE ? "timesheet.timeline"
                : controls.mode.getSelectedItem() == WorklogPeriod.Mode.MONTH ? "timesheet.monthly" : "timesheet.weekly"));
        controls.view.addActionListener(_ -> update.run());
        controls.mode.addActionListener(_ -> update.run());
        update.run();
        var mine = new JLabel(" · " + text("my.work"));
        mine.setForeground(Look.MUTED);
        var names = Box.createHorizontalBox();
        names.add(Box.createRigidArea(new Dimension(0, JBUI.scale(28))));
        names.add(title);
        names.add(mine);
        var hint = new JLabel(text("timeline.hint.short"));
        hint.setFont(Look.small(hint.getFont()));
        hint.setForeground(Look.MUTED);
        controls.view.addActionListener(_ -> hint.setVisible(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE));
        hint.setVisible(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE);
        var end = Box.createHorizontalBox();
        end.add(hint);
        end.add(controls.monthlyTable);
        heading.add(names, BorderLayout.CENTER);
        heading.add(end, BorderLayout.EAST);
        return heading;
    }

    /** One of a few values, all of them in sight. */
    private static <T> JPanel choice(JComboBox<T> values, String... icons) {
        var panel = new Look.Box(new GridLayout(1, 0, JBUI.scale(1), 0), TimelineColors.PANEL);
        panel.setBorder(JBUI.Borders.empty(3));
        var segments = new java.util.ArrayList<JToggleButton>();
        Runnable update = () -> {
            for (int i = 0; i < segments.size(); i++) {
                segments.get(i).setSelected(i == values.getSelectedIndex());
                segments.get(i).setEnabled(values.isEnabled());
            }
        };
        for (int i = 0; i < values.getItemCount(); i++) {
            int index = i;
            var segment = new FlatToggle(values.getItemAt(i).toString(), icons.length == 0 ? null : Look.icon(icons[i]), FlatButtonUI.Kind.SEGMENT);
            segment.addActionListener(_ -> {
                // Choosing a mode goes back to the current period, so the same one is not chosen again.
                if (values.getSelectedIndex() != index) values.setSelectedIndex(index);
                else update.run();
            });
            segments.add(segment);
            panel.add(segment);
        }
        values.addActionListener(_ -> update.run());
        values.addPropertyChangeListener("enabled", _ -> update.run());
        update.run();
        return panel;
    }
}
