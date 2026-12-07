package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiConsumer;

final class DayEntriesPanel extends JPanel {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private final BiConsumer<Selection, WorklogEntry> logTime;
    private final BiConsumer<Selection, WorklogEntry> deleteEntry;
    private transient Selection selection;

    DayEntriesPanel(BiConsumer<Selection, WorklogEntry> logTime,
                    BiConsumer<Selection, WorklogEntry> deleteEntry) {
        super(new BorderLayout());
        this.logTime = logTime;
        this.deleteEntry = deleteEntry;
        setPreferredSize(new Dimension(JBUI.scale(320), 0));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, JBColor.border()));
        setVisible(false);
    }

    Selection selection() { return selection; }

    void clear() {
        selection = null;
        removeAll();
        setVisible(false);
        revalidate();
        repaint();
    }

    void display(Selection day, List<WorklogEntry> entries, boolean canChange) {
        selection = day;
        removeAll();
        add(header(day), BorderLayout.NORTH);

        JPanel items = new JPanel();
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        if (entries.isEmpty()) {
            JBLabel empty = new JBLabel(text("no.entries"));
            empty.setBorder(JBUI.Borders.empty(8));
            items.add(empty);
        }
        for (WorklogEntry entry : entries) {
            items.add(entryRow(day, entry, canChange));
        }
        add(new JBScrollPane(items), BorderLayout.CENTER);

        JPanel footer = new JPanel(new CommandRow());
        footer.add(button(text("new.entry"), canChange, () -> logTime.accept(day, null)));
        add(footer, BorderLayout.SOUTH);
        setVisible(true);
        revalidate();
        repaint();
    }

    private JPanel header(Selection day) {
        JBLabel title = new JBLabel(day.key() + " · " + day.day());
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        JButton close = button("×", true, this::clear);
        close.setToolTipText(text("close.day.entries"));
        close.getAccessibleContext().setAccessibleName(text("close.day.entries"));
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBorder(JBUI.Borders.empty(6, 8));
        header.add(title, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);
        return header;
    }

    private JPanel entryRow(Selection day, WorklogEntry entry, boolean canChange) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(JBUI.Borders.empty(4, 8));
        String time = entry.started().atZoneSameInstant(WorklogPeriod.ZONE).format(TIME);
        JBLabel description = new JBLabel(time + " · " + entry.duration().exact());
        description.setToolTipText("Worklog #" + entry.id());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 0));
        actions.add(button(text("edit"), canChange, () -> logTime.accept(day, entry)));
        actions.add(button(text("delete"), canChange, () -> deleteEntry.accept(day, entry)));
        row.add(description, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static JButton button(String label, boolean enabled, Runnable action) {
        JButton button = new JButton(label);
        button.setEnabled(enabled);
        button.addActionListener(event -> action.run());
        return button;
    }

    record Selection(String key, LocalDate day) {}
}
