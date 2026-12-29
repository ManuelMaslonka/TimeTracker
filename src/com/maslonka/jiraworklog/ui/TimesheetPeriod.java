package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.time.LocalDate;
import java.util.List;

final class TimesheetPeriod {
    private final Project project;
    private final TimesheetControls controls;
    private final TimesheetView view;
    private WorklogPeriod period = initial();

    TimesheetPeriod(Project project, TimesheetControls controls, TimesheetView view) {
        this.project = project;
        this.controls = controls;
        this.view = view;
    }

    static LocalDate today() { return LocalDate.now(WorklogPeriod.ZONE); }
    static WorklogPeriod initial() { return WorklogPeriod.current(WorklogPeriod.Mode.WEEK, today()); }
    WorklogPeriod current() { return period; }

    void onChange(Runnable changed) {
        controls.previous.addActionListener(_ -> { show(period.move(-1)); changed.run(); });
        controls.next.addActionListener(_ -> { show(period.move(1)); changed.run(); });
        controls.today.addActionListener(_ -> { show(WorklogPeriod.current(mode(), today())); changed.run(); });
        controls.mode.addActionListener(_ -> { show(WorklogPeriod.current(mode(), today())); changed.run(); });
        controls.chooseStart.addActionListener(_ -> {
            LocalDate start = WorklogDialogs.chooseStart(project, period.start(), mode());
            if (start == null) return;
            show(new WorklogPeriod(start, 0, mode()));
            changed.run();
        });
    }

    void show(WorklogPeriod selected) {
        period = selected;
        controls.capacity.clear();
        view.details.clear();
        var locale = com.maslonka.jiraworklog.i18n.Texts.locale();
        var end = period.end().minusDays(1);
        String pattern = period.start().getYear() == end.getYear() ? "d MMM" : "d MMM yyyy";
        controls.interval.setText(period.start().format(java.time.format.DateTimeFormatter.ofPattern(pattern, locale))
                + " – " + end.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", locale)));
        if (period.mode() == WorklogPeriod.Mode.MONTH && period.start().getDayOfMonth() == 1) {
            controls.interval.setText(period.start().format(java.time.format.DateTimeFormatter.ofPattern("LLLL yyyy", locale)));
        }
        view.table.showPeriod(period);
        if (period.mode() == WorklogPeriod.Mode.MONTH) view.month.showReport(period, new WorklogReport(List.of()));
        view.timeline.showReport(period, new WorklogReport(List.of()));
    }

    private WorklogPeriod.Mode mode() { return (WorklogPeriod.Mode) controls.mode.getSelectedItem(); }
}
