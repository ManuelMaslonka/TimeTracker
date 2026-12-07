package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.icons.AllIcons;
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

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.io.IOException;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

final class WorklogPanel extends JPanel {
    private static final String CONNECTION = "CONNECTION";
    private final Project project;
    private final JBLabel status = new JBLabel(" ");
    private final JBLabel interval = new JBLabel();
    private final JButton previous = new JButton("‹");
    private final JButton next = new JButton("›");
    private final JButton reload = new JButton(text("refresh"));
    private final JButton add = new JButton(text("log.time"));
    private final JButton settings = new JButton(AllIcons.General.GearPlain);
    private final JButton chooseStart = new JButton(text("start.date"));
    private enum View {
        TABLE(text("table")), TIMELINE(text("timeline"));

        private final String label;
        View(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final JComboBox<View> view = new JComboBox<>(View.values());
    private final CardLayout views = new CardLayout();
    private final JPanel reportViews = new JPanel(views);
    private final ConnectionWelcome welcome = new ConnectionWelcome(this::openConnection);
    private boolean connectionRequired;
    private boolean busy;
    private java.util.function.Consumer<WorklogReport.Issue> openIssue = issue -> {};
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
        reportViews.add(welcome, CONNECTION);
        add(reportViews, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        add(details, BorderLayout.EAST);
        status.setBorder(JBUI.Borders.empty(6, 8));
        showPeriod(period, false);
        if (project != null) {
            if (JiraConnection.configuredSite() == null) {
                showConnectionSetup(text("enter.your.jira.url.email.and.api.token"));
            } else {
                SwingUtilities.invokeLater(() -> {
                    if (!project.isDisposed() && !busy) {
                        run(null, "");
                    }
                });
            }
        }
    }

    private JPanel toolbar(Runnable progressSettings) {
        settings.setToolTipText(text("settings"));
        settings.getAccessibleContext().setAccessibleName(text("settings"));
        settings.addActionListener(event -> {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem connection = new JMenuItem(text("jira.connection"));
            connection.addActionListener(selected -> openConnection());
            JMenuItem progress = new JMenuItem(text("progress"));
            progress.addActionListener(selected -> progressSettings.run());
            menu.add(connection);
            menu.add(progress);
            menu.add(LanguageSettings.menu(project));
            menu.show(settings, settings.getWidth() - menu.getPreferredSize().width, settings.getHeight());
        });
        previous.setToolTipText(text("previous.period"));
        next.setToolTipText(text("next.period"));
        interval.setFont(interval.getFont().deriveFont(Font.BOLD));
        configurePeriodControls();
        configureViewControl();
        configureActions();

        JPanel ranges = new JPanel(new CommandRow());
        for (JComponent component : List.of(view, mode, previous, interval, next, chooseStart)) {
            ranges.add(component);
        }
        JPanel actions = new JPanel(new CommandRow());
        actions.add(reload);
        actions.add(add);
        actions.add(settings);
        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.add(ranges);
        toolbar.add(actions);
        return toolbar;
    }

    private void configurePeriodControls() {
        previous.addActionListener(event -> showPeriod(period.move(-1), true));
        next.addActionListener(event -> showPeriod(period.move(1), true));
        mode.addActionListener(event -> showPeriod(WorklogPeriod.current(selectedMode(), today()), true));
        chooseStart.addActionListener(event -> {
            LocalDate start = WorklogDialogs.chooseStart(project, period.start(), selectedMode());
            if (start != null) {
                showPeriod(new WorklogPeriod(start, 0, selectedMode()), true);
            }
        });
    }

    private void configureViewControl() {
        view.getAccessibleContext().setAccessibleName(text("timesheet.view"));
        view.addActionListener(event -> {
            table.clearHover();
            showSelectedView();
        });
    }

    private void configureActions() {
        reload.addActionListener(event -> run(null, ""));
        add.addActionListener(event -> openAddDialog());
    }

    private void openConnection() {
        if (JiraConnection.configure(project)) {
            connectionRequired = false;
            showSelectedView();
            showPeriod(period, true);
        }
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

    void onOpenIssue(java.util.function.Consumer<WorklogReport.Issue> openIssue) {
        this.openIssue = openIssue;
    }

    void openDay(int row, int column) {
        if (column == 0) {
            var issue = table.issueAt(row);
            if (issue != null) {
                details.clear();
                openIssue.accept(issue);
            }
            return;
        }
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

    void refreshAfterIssueWorklog() {
        if (!busy && !connectionRequired) run(null, "");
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
                run(jira -> jira.add(draft.key(), draft.interval()), text("time.logged"));
            } else {
                run(jira -> jira.update(draft.key(), entry, draft.interval()), text("worklog.updated"));
            }
        }
    }

    private void deleteEntry(DayEntriesPanel.Selection selection, WorklogEntry entry) {
        if (WorklogDialogs.confirmDelete(project, selection.key(), entry)) {
            run(jira -> jira.delete(selection.key(), entry), text("worklog.deleted"));
        }
    }

    private void run(WorklogChange change, String success) {
        String site = JiraConnection.configuredSite();
        if (site == null) {
            showConnectionSetup(text("enter.your.jira.url.email.and.api.token"));
            return;
        }
        setBusy(true);
        status.setText(change == null ? text("loading.timesheet") : text("saving.changes.to.jira"));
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
        boolean connectionNeeded = false;
        try {
            WorklogGateway jira = JiraConnection.connect(site);
            if (jira == null) {
                app.invokeLater(() -> finish(null, text("unable.to.load.the.saved.token.reconnect.to.jira"), true));
                return;
            }
            if (change != null) {
                change.apply(jira);
                written = true;
            }
            report = jira.report(requested);
            message = (written ? success + " · " : "") + text("issues") + report.issues().size()
                    + text("click.a.day.cell.or.press.enter.to.open.entries");
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            connectionNeeded = ex instanceof JiraWorklogs.HttpFailure failure && failure.statusCode() == 401;
            message = failureMessage(ex, written, submitting, success);
        }
        WorklogReport loaded = report;
        String result = message;
        boolean needsConnection = connectionNeeded;
        app.invokeLater(() -> finish(loaded, result, needsConnection));
    }

    private static String failureMessage(Exception exception, boolean written, boolean submitting, String success) {
        String detail = exception instanceof JiraWorklogs.HttpFailure
                ? exception.getMessage() : text("check.your.jira.connection.and.permissions");
        if (written) {
            return success + text("could.not.refresh.the.timesheet");
        }
        if (submitting) {
            return text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying") + detail;
        }
        return text("could.not.load.the.timesheet") + detail;
    }

    private void finish(WorklogReport report, String message, boolean needsConnection) {
        if (project.isDisposed()) {
            return;
        }
        if (needsConnection) {
            showConnectionSetup(message);
        } else {
            if (report != null) {
                showReport(report);
            }
            status.setText(message);
        }
        setBusy(false);
    }

    void showReport(WorklogReport report) {
        connectionRequired = false;
        showSelectedView();
        table.showReport(report);
        timeline.showReport(period, report);
        updateControls();
    }

    void showConnectionSetup(String message) {
        connectionRequired = true;
        welcome.explain(message);
        status.setText(" ");
        details.clear();
        showSelectedView();
        updateControls();
    }

    private void showSelectedView() {
        views.show(reportViews, connectionRequired ? CONNECTION : selectedView().name());
    }

    private void updateControls() {
        for (JComponent action : List.of(previous, next, reload, add, chooseStart, mode, view)) {
            action.setEnabled(!busy && !connectionRequired);
        }
        settings.setEnabled(!busy);
        welcome.setBusy(busy);
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        updateControls();
        var selection = details.selection();
        if (selection != null) {
            details.display(selection, table.entriesFor(selection.key(), selection.day()), !busy);
        }
    }

    private interface WorklogChange {
        void apply(WorklogGateway jira) throws IOException, InterruptedException;
    }
}
