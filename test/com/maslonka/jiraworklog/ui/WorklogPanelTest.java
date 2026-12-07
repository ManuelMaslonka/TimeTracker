package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Timer;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class WorklogPanelTest {
    @Test
    public void opensIssueDetailFromTheKeyColumn() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var issue = new WorklogReport.Issue("DEMO-1", "Example", List.of());
            panel.showReport(new WorklogReport(List.of(issue)));
            var opened = new java.util.ArrayList<WorklogReport.Issue>();
            panel.onOpenIssue(opened::add);
            panel.openDay(0, 1);
            panel.openDay(-1, 0);
            assert opened.isEmpty();
            panel.openDay(0, 0);
            assert opened.equals(List.of(issue));
        });
    }

    @Test
    public void showsConnectionActionInTheEmptyReport() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var layout = (BorderLayout) panel.getLayout();
            var views = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            var prompt = (ConnectionWelcome) views.getComponent(2);
            var table = (JScrollPane) views.getComponent(0);

            panel.showConnectionSetup("Zadaj adresu Jira, e-mail a API token.");
            assert prompt.isVisible();
            assert !table.isVisible();
            assert buttons(prompt, "Connect to Jira…").getFirst().isEnabled();

            panel.showReport(new WorklogReport(List.of()));
            assert !prompt.isVisible();
            assert table.isVisible();
        });
    }

    @Test
    public void rendersWorklogTableAndTimeline() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var layout = (BorderLayout) panel.getLayout();
            var views = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            var scrollPane = (JScrollPane) views.getComponent(0);
            var table = (WorklogTable) scrollPane.getViewport().getView();
            var timeline = (WorklogTimeline) views.getComponent(1);
            var toolbar = (JPanel) layout.getLayoutComponent(BorderLayout.NORTH);
            var ranges = (JPanel) toolbar.getComponent(0);
            var view = (JComboBox<?>) ranges.getComponent(0);
            var details = (DayEntriesPanel) layout.getLayoutComponent(BorderLayout.EAST);
            LocalDate monday = WorklogPeriod.current(WorklogPeriod.Mode.WEEK,
                    LocalDate.now(WorklogPeriod.ZONE)).start();
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var second = new WorklogEntry("200", start.plusHours(2), WorklogDuration.parse("1h"));
            panel.showReport(new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(first, second)))));

            assert table.getColumnName(2).startsWith("Mon ");
            assert table.getValueAt(0, 2).equals("1.5h");
            assert table.getValueAt(0, 3).equals("");
            assert table.getRowCount() == 1;
            assert headerSum(table, 2).equals("1.5h");
            assert headerSum(table, 3).isEmpty();
            assert headerSum(table, table.getColumnCount() - 1).equals("1.5h");
            assert table.prepareRenderer(table.getCellRenderer(0, 3), 0, 3) != null;

            panel.openDay(1, 2);
            assert !details.isVisible();
            table.changeSelection(0, 2, false, false);
            var cell = table.getCellRect(0, 2, false);
            var click = new MouseEvent(table, MouseEvent.MOUSE_CLICKED, 1, 0,
                    cell.x + 2, cell.y + 2, 1, false, MouseEvent.BUTTON1);
            table.dispatchEvent(click);
            assert details.isVisible();
            assert details.selection().key().equals("DEMO-1");
            assert buttons(details, "Edit").size() == 2;
            assert buttons(details, "Delete").size() == 2;
            assert buttons(details, "+ New entry").size() == 1;
            table.getActionMap().get("ris.tasks.openDay").actionPerformed(null);
            assert !details.isVisible();

            assert !timeline.isVisible() && scrollPane.isVisible();
            view.setSelectedIndex(1);
            assert timeline.isVisible() && !scrollPane.isVisible();
            assert ((JPanel) timeline.getColumnHeader().getView()).getComponentCount() == 7;
            buttons(timeline, "DEMO-1 · 30m").getFirst().doClick(0);
            assert details.isVisible() && details.selection().day().equals(monday);
            assert buttons(details, "Edit").size() == 2;
            view.setSelectedIndex(0);
            assert scrollPane.isVisible() && !timeline.isVisible();
            assert table.getValueAt(0, 2).equals("1.5h");

            var overlap = new WorklogEntry("300", start.plusMinutes(15), WorklogDuration.parse("1h"));
            var night = new WorklogEntry("400", start.plusHours(14).plusMinutes(30), WorklogDuration.parse("1h"));
            var report = new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(first, overlap, second, night))));
            var mondayBlocks = TimelineLayout.blocks(report, monday);
            assert mondayBlocks.size() == 4;
            assert mondayBlocks.get(0).lane() == 0 && mondayBlocks.get(1).lane() == 1;
            assert mondayBlocks.get(0).lanes() == 2 && mondayBlocks.get(2).lanes() == 1;
            assert mondayBlocks.getLast().slot().until() == TimelineLayout.MINUTES_PER_DAY;
            var tuesdayBlocks = TimelineLayout.blocks(report, monday.plusDays(1));
            assert tuesdayBlocks.size() == 1;
            assert tuesdayBlocks.getFirst().slot().from() == 0 && tuesdayBlocks.getFirst().slot().until() == 30;
            assert tuesdayBlocks.getFirst().slot().entry().day().equals(monday);
            var zeroDuration = new WorklogEntry("500", start, new WorklogDuration(0));
            assert TimelineLayout.blocks(new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(zeroDuration)))), monday).isEmpty();
            var lastMinute = new WorklogEntry("600",
                    monday.atTime(23, 59).atZone(WorklogPeriod.ZONE).toOffsetDateTime(),
                    WorklogDuration.parse("30m"));
            var clipped = TimelineLayout.blocks(new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(lastMinute)))), monday);
            assert clipped.getFirst().slot().until() == TimelineLayout.MINUTES_PER_DAY;
            var month = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, monday);
            timeline.showReport(month, report);
            assert ((JPanel) timeline.getColumnHeader().getView()).getComponentCount() == month.days();

            var dragged = new ArrayList<TimelineLayout.Range>();
            var interactiveTimeline = new WorklogTimeline(selection -> {}, dragged::add, edit -> {});
            var week = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday);
            interactiveTimeline.showReport(week, new WorklogReport(List.of()));
            var days = (JPanel) interactiveTimeline.getViewport().getView();
            var thursday = days.getComponent(3);
            int hour = days.getPreferredSize().height / 24;
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_PRESSED, 1, 0,
                    8, 18 * hour, 1, false, MouseEvent.BUTTON1));
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_DRAGGED, 2,
                    MouseEvent.BUTTON1_DOWN_MASK, 8, 20 * hour, 0, false));
            assert dragged.isEmpty();
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_RELEASED, 3, 0,
                    8, 20 * hour, 1, false, MouseEvent.BUTTON1));
            assert dragged.equals(List.of(new TimelineLayout.Range(monday.plusDays(3), 1080, 1200)));
            assert TimelineLayout.snapRange(monday, 1172, 1082).equals(new TimelineLayout.Range(monday, 1080, 1170));
            assert TimelineLayout.snapRange(monday, 1426, 1480).until() == 1440;
            assert TimelineLayout.snapRange(monday, -30, -10).equals(new TimelineLayout.Range(monday, 0, 15));

            assert TimelineLayout.snapRange(monday, 1079, 1199).equals(new TimelineLayout.Range(monday, 1080, 1200));
            var moved = TimelineLayout.move(mondayBlocks.getFirst().slot(), monday.plusDays(2), 17);
            assert moved.range().from() == 555;
            assert moved.interval().start().toLocalDate().equals(monday.plusDays(2));
            assert moved.interval().duration().seconds() == 1800;
            assert TimelineLayout.move(mondayBlocks.getFirst().slot(), monday.plusDays(2), -1000)
                    .range().from() == 0;
            var resized = TimelineLayout.resize(mondayBlocks.getFirst().slot(), 601);
            assert resized.range().until() == 600;
            assert resized.interval().duration().seconds() == 3600;
            var resizeToDayEnd = TimelineLayout.resize(mondayBlocks.getLast().slot(), 2000);
            assert resizeToDayEnd.range().until() == TimelineLayout.MINUTES_PER_DAY;
            assert resizeToDayEnd.interval().duration().seconds() == 1800;
            var moveDraft = new WorklogTimeFields(monday.plusDays(2), first,
                    java.time.LocalTime.NOON, null, moved.interval());
            assert moveDraft.validateFields() == null;
            assert moveDraft.interval().equals(moved.interval());

            var time = new WorklogTimeFields(monday, null, java.time.LocalTime.of(18, 0), "20:00", null);
            assert time.validateFields() == null;
            assert time.interval().start().toLocalTime().equals(java.time.LocalTime.of(18, 0));
            assert time.interval().duration().seconds() == 7200;
            var fullDay = new WorklogTimeFields(monday, null, java.time.LocalTime.MIDNIGHT, "24:00", null);
            assert fullDay.interval().duration().seconds() == 86400;

            var actions = new ArrayList<String>();
            var dayPanel = new DayEntriesPanel(
                    (day, entry) -> actions.add(entry == null ? "new:" + day.key() : "edit:" + entry.id()),
                    (day, entry) -> actions.add("delete:" + entry.id()));
            var selection = new DayEntriesPanel.Selection("DEMO-1", monday);
            dayPanel.display(selection, List.of(first, second), true);
            buttons(dayPanel, "Edit").getLast().doClick(0);
            buttons(dayPanel, "Delete").getFirst().doClick(0);
            buttons(dayPanel, "+ New entry").getFirst().doClick(0);
            assert actions.equals(List.of("edit:200", "delete:100", "new:DEMO-1"));
            dayPanel.display(selection, List.of(second), false);
            assert !buttons(dayPanel, "Delete").getFirst().isEnabled();
            buttons(dayPanel, "×").getFirst().doClick(0);
            assert !dayPanel.isVisible();

            var invalidTime = new WorklogTimeFields(monday, null, java.time.LocalTime.NOON, null, null);
            assert invalidTime.validateFields() != null;
            panel.showReport(new WorklogReport(List.of()));
            assert table.getRowCount() == 0;
            assert headerSum(table, 2).isEmpty();
            assert headerSum(table, table.getColumnCount() - 1).isEmpty();
        });
        verifyDelayedPlus();
        verifyDraggingExistingBlock();
    }

    @Test
    public void clampsDraggedTimelineRangeAtDayBoundaries() {
        LocalDate day = LocalDate.of(2026, 11, 30);
        assert TimelineLayout.snapRange(day, Integer.MIN_VALUE, Integer.MIN_VALUE)
                .equals(new TimelineLayout.Range(day, 0, 15));
        assert TimelineLayout.snapRange(day, Integer.MAX_VALUE, Integer.MAX_VALUE)
                .equals(new TimelineLayout.Range(day, TimelineLayout.MINUTES_PER_DAY - 15,
                        TimelineLayout.MINUTES_PER_DAY));
    }

    private static void verifyDraggingExistingBlock() throws Exception {
        var edits = new ArrayList<TimelineLayout.Edit>();
        var clicked = new ArrayList<DayEntriesPanel.Selection>();
        LocalDate day = LocalDate.of(2026, 11, 30);
        SwingUtilities.invokeAndWait(() -> {
            var timeline = new WorklogTimeline(clicked::add, range -> {}, edits::add);
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, day);
            var entry = new WorklogEntry("100", day.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime(),
                    WorklogDuration.parse("30m"));
            timeline.showReport(period, new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(entry)))));
            var columns = (JPanel) timeline.getViewport().getView();
            columns.setSize(columns.getPreferredSize());
            columns.doLayout();
            var monday = (JPanel) columns.getComponent(0);
            monday.doLayout();
            var button = (JButton) monday.getComponent(0);
            int hour = columns.getHeight() / 24;
            drag(button, 8, 8, monday.getWidth() + 8, 8 + hour / 4);
            drag(button, 8, button.getHeight() - 3, 8, button.getHeight() - 3 + hour / 2);
        });
        SwingUtilities.invokeAndWait(() -> {
            assert clicked.isEmpty();
            assert edits.size() == 2;
            var move = edits.getFirst();
            assert !move.resize();
            assert move.interval().start().toLocalDate().equals(day.plusDays(1));
            assert move.interval().start().toLocalTime().equals(java.time.LocalTime.of(9, 15));
            assert move.interval().duration().seconds() == 1800;
            var resize = edits.getLast();
            assert resize.resize();
            assert resize.interval().duration().seconds() == 3600;
        });
    }

    private static void drag(Component target, int x, int y, int endX, int endY) {
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_PRESSED, 1, 0,
                x, y, 1, false, MouseEvent.BUTTON1));
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_DRAGGED, 2,
                MouseEvent.BUTTON1_DOWN_MASK, endX, endY, 0, false));
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_RELEASED, 3, 0,
                endX, endY, 1, false, MouseEvent.BUTTON1));
    }

    private static void verifyDelayedPlus() throws Exception {
        var callbacks = new ArrayList<String>();
        WorklogTable[] holder = new WorklogTable[1];
        var check = new FutureTask<Void>(() -> {
            var table = holder[0];
            assert renderedText(table, 0, 3).equals("+");
            assert renderedText(table, 0, 4).isEmpty();
            assert renderedText(table, 1, 3).isEmpty();
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_EXITED, 1, 0, -1, -1, 0, false));
            assert renderedText(table, 0, 3).isEmpty();
            table.changeSelection(0, 3, false, false);
            table.getActionMap().get("ris.tasks.openDay").actionPerformed(null);
            assert callbacks.equals(List.of("0:3"));
            return null;
        });
        SwingUtilities.invokeAndWait(() -> {
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, LocalDate.of(2026, 11, 30));
            var table = new WorklogTable(period, (row, column) -> callbacks.add(row + ":" + column));
            holder[0] = table;
            table.showPeriod(period);
            var entry = new WorklogEntry("100", period.start().atTime(9, 0)
                    .atZone(WorklogPeriod.ZONE).toOffsetDateTime(), WorklogDuration.parse("30m"));
            table.showReport(new WorklogReport(List.of(
                    new WorklogReport.Issue("DEMO-1", "Demo", List.of(entry)),
                    new WorklogReport.Issue("DEMO-2", "Druhý ticket", List.of(entry)))));
            var cell = table.getCellRect(0, 3, false);
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_MOVED, 1, 0,
                    cell.x + 2, cell.y + 2, 0, false));
            assert renderedText(table, 0, 3).isEmpty();
            Timer verify = new Timer(700, event -> check.run());
            verify.setRepeats(false);
            verify.start();
        });
        check.get(5, TimeUnit.SECONDS);
    }

    private static String headerSum(WorklogTable table, int column) {
        var header = (JPanel) table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                table, table.getColumnName(column), false, false, -1, column);
        header.setBounds(0, 0, table.getColumnModel().getColumn(column).getWidth(),
                header.getPreferredSize().height);
        var total = (JLabel) header.getComponent(1);
        assert total.getHeight() > 0;
        return total.getText();
    }

    private static String renderedText(WorklogTable table, int row, int column) {
        return ((JLabel) table.prepareRenderer(table.getCellRenderer(row, column), row, column)).getText();
    }

    private static List<JButton> buttons(Component component, String text) {
        List<JButton> result = new ArrayList<>();
        if (component instanceof JButton button && text.equals(button.getText())) {
            result.add(button);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(buttons(child, text));
            }
        }
        return result;
    }
}
