package com.maslonka.jiraworklog.ui;


import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.JPanel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;

final class DayEntriesPanel extends JPanel {
    private final transient BiConsumer<Selection, WorklogEntry> logTime;
    private final transient BiConsumer<Selection, WorklogEntry> deleteEntry;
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
        var content = new DayEntriesContent(day, canChange, this::clear, entry -> logTime.accept(day, entry),
                entry -> deleteEntry.accept(day, entry));
        add(content.header(), BorderLayout.NORTH);
        add(content.entries(entries), BorderLayout.CENTER);
        add(content.footer(), BorderLayout.SOUTH);
        setVisible(true);
        revalidate();
        repaint();
    }

    record Selection(String key, LocalDate day) {}
}
