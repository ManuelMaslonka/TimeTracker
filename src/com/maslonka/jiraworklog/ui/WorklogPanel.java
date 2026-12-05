package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

final class WorklogPanel extends JPanel {
    private final Project project;
    private final JBLabel status = new JBLabel("Nastav pripojenie k Jire a načítaj výkaz.");
    private final JBLabel interval = new JBLabel();
    private final JButton previous = new JButton("‹");
    private final JButton next = new JButton("›");
    private final JButton reload = new JButton("Obnoviť");
    private final JButton add = new JButton("+ Zapísať čas");
    private final JButton setup = new JButton("Pripojenie…");
    private final JButton chooseStart = new JButton("Začiatok…");
    private enum View {
        TABLE("Tabuľka"), TIMELINE("Časová os");

        private final String label;
        View(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final JComboBox<View> view = new JComboBox<>(View.values());
    private final CardLayout views = new CardLayout();
    private final JPanel reportViews = new JPanel(views);
    private final JComboBox<WorklogPeriod.Mode> mode = new JComboBox<>(WorklogPeriod.Mode.values());
    private WorklogPeriod period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, today());
    private final WorklogTable table = new WorklogTable(period, this::openDay);
    private final WorklogTimeline timeline = new WorklogTimeline(this::openTimelineDay, this::logTimelineRange, this::editTimelineRange);
    private final DayEntriesPanel details = new DayEntriesPanel(this::logTime, this::deleteEntry);

    WorklogPanel(Project project, Runnable progressSettings) {
        super(new BorderLayout());
        this.project = project;
        add(toolbar(progressSettings), BorderLayout.NORTH);
        var tableScroll = new JBScrollPane(table);
        tableScroll.getVerticalScrollBar().addAdjustmentListener(event -> table.clearHover());
        tableScroll.getHorizontalScrollBar().addAdjustmentListener(event -> table.clearHover());
        reportViews.add(tableScroll, View.TABLE.name());
        reportViews.add(timeline, View.TIMELINE.name());
        add(reportViews, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        add(details, BorderLayout.EAST);
        status.setBorder(JBUI.Borders.empty(6, 8));
        showPeriod(period, false);
    }

    private JPanel toolbar(Runnable progressSettings) {
        JButton settings = new JButton("Progres…");
        settings.addActionListener(event -> progressSettings.run());
        previous.setToolTipText("Predchádzajúce obdobie");
        next.setToolTipText("Nasledujúce obdobie");
        interval.setFont(interval.getFont().deriveFont(Font.BOLD));
        configurePeriodControls();
        configureViewControl();
        configureActions();

        JPanel ranges = new JPanel(new FlowLayout(FlowLayout.LEADING));
        for (JComponent component : List.of(view, mode, previous, interval, next, chooseStart)) {
            ranges.add(component);
        }
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        for (JComponent component : List.of(reload, add, setup, settings)) {
            actions.add(component);
        }
        JPanel toolbar = new JPanel(new GridLayout(0, 1));
        toolbar.add(ranges);
        toolbar.add(actions);
        return toolbar;
    }

    private void configurePeriodControls() {
        previous.addActionListener(event -> showPeriod(period.move(-1), true));
        next.addActionListener(event -> showPeriod(period.move(1), true));
        mode.addActionListener(event -> showPeriod(WorklogPeriod.current(selectedMode(), today()), true));
        chooseStart.addActionListener(event -> {
            LocalDate start = WorklogDialogs.chooseStart(project, period.start());
            if (start != null) {
                showPeriod(new WorklogPeriod(start, 0, selectedMode()), true);
            }
        });
    }

    private void configureViewControl() {
        view.getAccessibleContext().setAccessibleName("Zobrazenie výkazu");
        view.addActionListener(event -> {
            table.clearHover();
            views.show(reportViews, selectedView().name());
        });
    }

    private void configureActions() {
        reload.addActionListener(event -> run(null, ""));
        add.addActionListener(event -> openAddDialog());
        setup.addActionListener(event -> {
            if (JiraConnection.configure(project)) {
                showPeriod(period, true);
            }
        });
    }

    private void openAddDialog() {
        if (selectedView() == View.TIMELINE) {
            var selection = details.selection();
            logTime(selection == null ? new DayEntriesPanel.Selection("", today()) : selection, null);
            return;
        }
        var issue = table.issueAt(table.getSelectedRow());
        int column = table.getSelectedColumn();
        String key = issue == null ? "" : issue.key();
        LocalDate day = table.isDay(column) ? table.day(column) : today();
        logTime(new DayEntriesPanel.Selection(key, day), null);
    }

    private void showPeriod(WorklogPeriod selected, boolean refresh) {
        period = selected;
        details.clear();
        interval.setText(period.start() + " – " + period.end().minusDays(1));
        table.showPeriod(period);
        timeline.showReport(period, new WorklogReport(List.of()));
        if (refresh) {
            run(null, "");
        }
    }

    private View selectedView() { return (View) view.getSelectedItem(); }

    private WorklogPeriod.Mode selectedMode() {
        return (WorklogPeriod.Mode) mode.getSelectedItem();
    }

    private static LocalDate today() { return LocalDate.now(WorklogPeriod.ZONE); }

    void openDay(int row, int column) {
        if (!reload.isEnabled() || !table.isWorklogCell(row, column)) {
            return;
        }
        var selection = new DayEntriesPanel.Selection(table.issueAt(row).key(), table.day(column));
        var entries = table.entriesFor(selection.key(), selection.day());
        if (entries.isEmpty()) {
            details.display(selection, entries, true);
            logTime(selection, null);
        } else if (selection.equals(details.selection())) {
            details.clear();
        } else {
            details.display(selection, entries, true);
        }
    }

    private void openTimelineDay(DayEntriesPanel.Selection selection) {
        if (reload.isEnabled()) {
            if (selection.equals(details.selection())) {
                details.clear();
            } else {
                details.display(selection, table.entriesFor(selection.key(), selection.day()), true);
            }
        }
    }

    void logForTask(String key) {
        if (add.isEnabled()) {
            logTime(new DayEntriesPanel.Selection(key, today()), null);
        }
    }

    private void logTimelineRange(TimelineLayout.Range range) {
        if (add.isEnabled()) {
            var day = range.day();
            var from = day.atStartOfDay().plusMinutes(range.from()).toLocalTime();
            String until = range.until() == TimelineLayout.MINUTES_PER_DAY ? "24:00"
                    : day.atStartOfDay().plusMinutes(range.until()).toLocalTime().toString();
            logTime(new DayEntriesPanel.Selection("", day), null, from, until, null);
        }
    }

    private void logTime(DayEntriesPanel.Selection selection, WorklogEntry entry) {
        logTime(selection, entry, LocalTime.NOON, null, null);
    }

    private void editTimelineRange(TimelineLayout.Edit edit) {
        if (!add.isEnabled()) {
            return;
        }
        WorklogInterval proposed;
        try {
            proposed = edit.interval();
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
            return;
        }
        var original = edit.slot().entry();
        if (!original.started().isEqual(proposed.start()) || !original.duration().equals(proposed.duration())) {
            logTime(new DayEntriesPanel.Selection(edit.slot().issue().key(), edit.range().day()), original,
                    LocalTime.NOON, null, proposed);
        }
    }

    private void logTime(DayEntriesPanel.Selection selection, WorklogEntry entry, LocalTime from, String until,
                         WorklogInterval proposal) {
        var draft = WorklogDialogs.logTime(project, selection.key(), selection.day(), entry, from, until, proposal);
        if (draft != null) {
            if (entry == null) {
                run(jira -> jira.add(draft.key(), draft.interval()), "Čas zapísaný.");
            } else {
                run(jira -> jira.update(draft.key(), entry, draft.interval()), "Worklog upravený.");
            }
        }
    }

    private void deleteEntry(DayEntriesPanel.Selection selection, WorklogEntry entry) {
        if (WorklogDialogs.confirmDelete(project, selection.key(), entry)) {
            run(jira -> jira.delete(selection.key(), entry), "Worklog vymazaný.");
        }
    }

    private void run(WorklogChange change, String success) {
        String site = JiraConnection.configuredSite();
        if (site == null) {
            status.setText("Najprv nastav pripojenie k Jire.");
            return;
        }
        setBusy(true);
        status.setText(change == null ? "Načítavam výkaz…" : "Ukladám zmenu v Jire…");
        WorklogPeriod requested = period;
        var app = ApplicationManager.getApplication();
        app.executeOnPooledThread(() -> executeWorklogChange(app, change, success, site, requested));
    }

    private void executeWorklogChange(com.intellij.openapi.application.Application app, WorklogChange change,
                                      String success, String site, WorklogPeriod requested) {
        WorklogReport report = null;
        String message;
        boolean written = false;
        boolean submitting = change != null;
        try {
            WorklogGateway jira = JiraConnection.connect(site);
            if (jira == null) {
                app.invokeLater(() -> finish(null, "API token chýba v Password Safe. Otvor Pripojenie…"));
                return;
            }
            if (change != null) {
                change.apply(jira);
                written = true;
            }
            report = jira.report(requested);
            message = (written ? success + " · " : "") + "Tickety (" + report.issues().size()
                    + ") · Klik alebo Enter na deň otvorí záznamy";
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            message = failureMessage(ex, written, submitting, success);
        }
        WorklogReport loaded = report;
        String result = message;
        app.invokeLater(() -> finish(loaded, result));
    }

    private static String failureMessage(Exception exception, boolean written, boolean submitting, String success) {
        String detail = exception instanceof IOException && exception.getMessage() != null
                && exception.getMessage().startsWith("Jira vrátila HTTP")
                ? exception.getMessage() : "Skontroluj pripojenie a oprávnenia v Jire.";
        if (written) {
            return success + " Výkaz sa nepodarilo obnoviť.";
        }
        if (submitting) {
            return "Zmenu sa nepodarilo potvrdiť. Pred opakovaním over worklog v Jire. " + detail;
        }
        return "Výkaz sa nepodarilo načítať. " + detail;
    }

    private void finish(WorklogReport report, String message) {
        if (project.isDisposed()) {
            return;
        }
        if (report != null) {
            showReport(report);
        }
        status.setText(message);
        setBusy(false);
    }

    void showReport(WorklogReport report) {
        table.showReport(report);
        timeline.showReport(period, report);
    }

    private void setBusy(boolean busy) {
        for (JComponent button : List.of(previous, next, reload, add, setup, chooseStart, mode)) {
            button.setEnabled(!busy);
        }
        var selection = details.selection();
        if (selection != null) {
            details.display(selection, table.entriesFor(selection.key(), selection.day()), !busy);
        }
    }

    private interface WorklogChange {
        void apply(WorklogGateway jira) throws IOException, InterruptedException;
    }
}
