package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.*;
import java.awt.*;
import java.text.MessageFormat;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import static com.maslonka.jiraworklog.ui.TimesheetTotals.duration;

final class WorkCapacitySummary extends JPanel {
    final JToggleButton details = new FlatToggle(text("details.show"), null, FlatButtonUI.Kind.OUTLINE);
    private final JBLabel logged = new JBLabel();
    private final JBLabel counted = new JBLabel();
    private final JBLabel delta = new JBLabel();
    private final JBLabel target = new JBLabel();
    private final JBLabel direction = new JBLabel();
    private final JBLabel credit = new JBLabel();
    private final JBLabel status = new JBLabel();
    private final JPanel progress = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            Look.bar(g, 0, (getHeight() - JBUI.scale(5)) / 2, getWidth(), JBUI.scale(5), ratio, Look.KEY);
        }
    };
    private double ratio;
    private WorklogPeriod period;
    private WorklogReport report;
    private boolean pending;

    WorkCapacitySummary() {
        super(new CommandRow());
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, TimelineColors.GRID),
                JBUI.Borders.empty(5, 8)));
        progress.setOpaque(false);
        progress.setPreferredSize(JBUI.size(180, 14));
        add(metric(new JBLabel(text("issue.activity.logged")), logged, new JBLabel(text("logged.actual"))));
        add(metric(target, counted, progress));
        add(metric(direction, delta, credit));
        status.setForeground(Look.MUTED);
        add(status);
        details.addItemListener(_ -> details.setText(text(details.isSelected() ? "details.hide" : "details.show")));
        add(CommandRow.atEnd(details));
        clear();
    }

    private JPanel metric(JBLabel caption, JBLabel value, JComponent foot) {
        var panel = new JPanel(new BorderLayout(0, JBUI.scale(1)));
        panel.setOpaque(false);
        boolean first = getComponentCount() == 0;
        panel.setBorder(first ? JBUI.Borders.emptyRight(26) : BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, TimelineColors.GRID), JBUI.Borders.empty(0, 16, 0, 12)));
        for (var label : new JComponent[]{caption, foot}) {
            label.setFont(Look.small(caption.getFont()));
            label.setForeground(Look.MUTED);
        }
        value.setFont(value.getFont().deriveFont(Font.BOLD, value.getFont().getSize2D() * 1.54f));
        value.setForeground(Look.TEXT);
        panel.add(caption, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        panel.add(foot, BorderLayout.SOUTH);
        return panel;
    }

    void narrow(boolean narrow) {
        progress.setPreferredSize(JBUI.size(narrow ? 80 : 180, 14));
        revalidate();
    }

    void clear() {
        report = null;
        setVisible(false);
    }

    void show(WorklogPeriod period, WorklogReport report, boolean pending) {
        this.period = period;
        this.report = report;
        this.pending = pending;
        refresh();
    }

    void refresh() {
        if (report == null) return;
        var balance = TimesheetTotals.forPeriod(period, report);
        long difference = balance.difference();
        logged.setText(duration(balance.logged()));
        counted.setText(duration(balance.accounted()));
        target.setText(MessageFormat.format(text(pending ? "capacity.projected" : "capacity.accounted"),
                "", duration(balance.target())).strip().replace("  ", " "));
        progress.setVisible(balance.target() > 0);
        ratio = balance.target() > 0 ? (double) balance.accounted() / balance.target() : 0;
        progress.getAccessibleContext().setAccessibleName(target.getText());
        String label = MessageFormat.format(text(difference < 0 ? "capacity.over" : "capacity.remaining"), "").strip();
        direction.setText(label.isEmpty() ? "" : label.substring(0, 1).toUpperCase(com.maslonka.jiraworklog.i18n.Texts.locale()) + label.substring(1));
        delta.setText((difference < 0 ? "+" : "") + duration(Math.abs(difference)));
        delta.setForeground(difference > 0 ? Look.AMBER : Look.GREEN);
        credit.setText(balance.credited() == 0 ? " " : MessageFormat.format(text("capacity.credit"), duration(balance.credited())));
        status.setText(TimesheetHolidays.status(period));
        status.setVisible(!status.getText().isEmpty());
        String total = MessageFormat.format(text(pending ? "capacity.projected" : "capacity.accounted"),
                duration(balance.accounted()), duration(balance.target()));
        String breakdown = TimesheetTotals.breakdown(balance);
        setToolTipText(breakdown.isEmpty() ? total : total + " · " + breakdown);
        setVisible(true);
        revalidate();
        repaint();
    }
}
