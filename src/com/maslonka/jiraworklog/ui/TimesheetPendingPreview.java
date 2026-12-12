package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.util.function.BiConsumer;
import java.util.ArrayDeque;
import java.util.List;

final class TimesheetPendingPreview {
    private final WorklogTable table;
    private final BiConsumer<WorklogReport, WorklogPeriod> show;
    private WorklogReport confirmed;
    private final ArrayDeque<Write> queue = new ArrayDeque<>();

    TimesheetPendingPreview(WorklogTable table, BiConsumer<WorklogReport, WorklogPeriod> show) {
        this.table = table;
        this.show = show;
    }

    boolean saving() { return !queue.isEmpty(); }
    List<Write> writes() { return List.copyOf(queue); }
    final List<String> problems = new java.util.ArrayList<>();
    int size() { return queue.size(); }
    Write next() { return queue.peekFirst(); }

    void enqueue(Write write, WorklogPeriod period) {
        if (!saving()) confirmed = table.report();
        queue.addLast(write);
        render(period);
    }

    void complete(WorklogReport report, WorklogPeriod period, boolean disconnected) {
        queue.removeFirst();
        if (report != null) confirmed = report;
        if (disconnected) queue.clear();
        render(period);
    }

    private void render(WorklogPeriod period) {
        table.putClientProperty(PendingWorklog.class, List.copyOf(queue));
        var projected = confirmed;
        for (var write : queue) projected = write.change().preview(projected, period);
        show.accept(projected, period);
    }

    record Write(String site, PendingWorklog change, String success) {}
}
