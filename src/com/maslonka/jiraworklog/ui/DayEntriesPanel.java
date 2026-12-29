package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.*;
import java.awt.*;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.maslonka.jiraworklog.i18n.Texts.text;

/** Worklogs of a day: all of them, or those of the selected issue. */
final class DayEntriesPanel extends JPanel {
    private final transient BiConsumer<Selection, WorklogEntry> logTime;
    private final transient BiConsumer<Selection, WorklogEntry> deleteEntry;
    transient Function<String, WorklogReport.Issue> issue = _ -> null;
    private transient Selection selection;
    private final transient ContentReveal reveal = new ContentReveal(this);
    private final transient Consumer<String> openIssue;

    DayEntriesPanel(BiConsumer<Selection, WorklogEntry> logTime,
                    BiConsumer<Selection, WorklogEntry> deleteEntry, Consumer<String> openIssue) {
        super(new BorderLayout());
        this.logTime = logTime;
        this.deleteEntry = deleteEntry;
        this.openIssue = openIssue;
        setPreferredSize(new Dimension(JBUI.scale(315), 0));
        setBackground(TimelineColors.PANEL);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, TimelineColors.GRID));
        setVisible(false);
    }

    Selection selection() { return selection; }

    private void setSelection(Selection next) {
        var previous = selection;
        selection = next;
        firePropertyChange("selection", previous, next);
    }

    void clear() {
        reveal.stop();
        setSelection(null);
        removeAll();
        setVisible(false);
        revalidate();
        repaint();
    }

    void overview(LocalDate date, WorklogReport report, boolean canChange) {
        var cards = new ArrayList<JComponent>();
        for (var each : report.issues()) {
            var day = new Selection(each.key(), date);
            for (var entry : WorklogReportRows.entriesFor(report, each.key(), date)) {
                cards.add(DayWorklogRow.create(title(each.key(), each, false), entry, canChange,
                        () -> logTime.accept(day, entry), () -> deleteEntry.accept(day, entry)));
            }
        }
        show(null, date, report.total(date).seconds(), cards, null);
    }

    void display(Selection day, List<WorklogEntry> entries, boolean canChange) {
        boolean opening = selection == null;
        setSelection(day);
        var cards = new ArrayList<JComponent>();
        for (var entry : entries) {
            cards.add(DayWorklogRow.create(null, entry, canChange,
                    () -> logTime.accept(day, entry), () -> deleteEntry.accept(day, entry)));
        }
        var add = DayWorklogRow.action(PluginButtons.button(text("new.entry"), AllIcons.General.Add), canChange,
                () -> logTime.accept(day, null));
        show(title(day.key(), issue.apply(day.key()), true), day.day(),
                entries.stream().mapToLong(entry -> entry.duration().seconds()).sum(), cards, add);
        if (opening) reveal.play(this);
    }

    private void show(JComponent title, LocalDate date, long seconds, List<JComponent> cards, JButton add) {
        removeAll();
        var rows = new IssueSurface(new com.intellij.ui.components.panels.VerticalLayout(JBUI.scale(8)));
        rows.setOpaque(false);
        rows.setBorder(JBUI.Borders.empty(12, 14));
        rows.add(heading(cards.size()));
        if (title != null) rows.add(title);
        var facts = new JPanel(new GridLayout(1, 2));
        facts.setOpaque(false);
        facts.setBorder(JBUI.Borders.empty(6, 0, 8, 0));
        facts.add(fact(text("issue.activity.date"), DateTimeFormatter.ofPattern("EEE d MMM", Texts.locale()).format(date)));
        facts.add(fact(text("issue.activity.logged"), TimesheetTotals.duration(seconds)));
        rows.add(facts);
        var caption = new JLabel(text("worklog.entries").toUpperCase(Texts.locale()));
        caption.setFont(Look.small(caption.getFont()));
        caption.setForeground(Look.MUTED);
        caption.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, TimelineColors.GRID),
                JBUI.Borders.emptyTop(16)));
        rows.add(caption);
        if (cards.isEmpty()) {
            var empty = new JLabel(text("no.entries"));
            empty.setForeground(Look.MUTED);
            rows.add(empty);
        }
        cards.forEach(rows::add);
        if (add != null) {
            var line = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, JBUI.scale(6)));
            line.setOpaque(false);
            line.add(add);
            rows.add(line);
        }
        var scroll = new JBScrollPane(rows, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        setVisible(true);
        revalidate();
        repaint();
    }

    private JComponent heading(int count) {
        var heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        var title = new JLabel(text("worklog.details"));
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        title.setForeground(Look.TEXT);
        var amount = new JLabel(entries(count));
        amount.setFont(Look.small(amount.getFont()));
        amount.setForeground(Look.MUTED);
        heading.add(title, BorderLayout.CENTER);
        var end = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
        end.setOpaque(false);
        end.add(amount);
        if (selection != null) {
            var close = PluginButtons.compact(AllIcons.Actions.Close, text("close.day.entries"));
            close.setPreferredSize(JBUI.size(24, 20));
            close.addActionListener(_ -> clear());
            end.add(close);
        }
        heading.add(end, BorderLayout.EAST);
        return heading;
    }

    static String entries(int count) { return MessageFormat.format(text("entries.count"), count); }

    /** The key opens the issue, the summary is below it. */
    private JComponent title(String key, WorklogReport.Issue about, boolean large) {
        var lines = new JPanel(new GridBagLayout());
        lines.setOpaque(false);
        var place = new GridBagConstraints();
        place.gridx = 0;
        place.insets = JBUI.insetsRight(9);
        lines.add(new JLabel(JiraIssueIcons.type(about == null ? "" : about.type())), place);
        place.gridx = 1;
        place.weightx = 1;
        place.anchor = GridBagConstraints.LINE_START;
        place.insets = JBUI.emptyInsets();
        lines.add(WorklogIssueLink.create(key, () -> openIssue.accept(key)), place);
        if (about == null) return lines;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = JBUI.insetsTop(large ? 6 : 3);
        var summary = new WrappedText(about.summary());
        if (large) summary.setFont(summary.getFont().deriveFont(Font.BOLD, summary.getFont().getSize2D() * 1.08f));
        lines.add(summary, place);
        if (large) {
            String project = key.substring(0, Math.max(0, key.lastIndexOf('-')));
            var kind = new JLabel(about.type().isEmpty() ? project : about.type() + " · " + project);
            kind.setFont(Look.small(kind.getFont()));
            kind.setForeground(Look.MUTED);
            lines.add(kind, place);
        }
        return lines;
    }

    private static JComponent fact(String name, String value) {
        var fact = new JPanel(new BorderLayout(0, JBUI.scale(5)));
        fact.setOpaque(false);
        var caption = new JLabel(name);
        caption.setFont(Look.small(caption.getFont()));
        caption.setForeground(Look.MUTED);
        var content = new JLabel(value);
        content.setFont(content.getFont().deriveFont(Font.BOLD));
        content.setForeground(Look.TEXT);
        fact.add(caption, BorderLayout.NORTH);
        fact.add(content, BorderLayout.CENTER);
        return fact;
    }

    @Override protected void paintChildren(Graphics graphics) { reveal.paint(graphics, super::paintChildren); }

    record Selection(String key, LocalDate day) {}
}
