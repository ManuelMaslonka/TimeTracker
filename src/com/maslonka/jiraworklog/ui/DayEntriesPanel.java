package com.maslonka.jiraworklog.ui;


import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;

import javax.swing.JPanel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class DayEntriesPanel extends JPanel {
    private final transient BiConsumer<Selection, WorklogEntry> logTime;
    private final transient BiConsumer<Selection, WorklogEntry> deleteEntry;
    private transient Selection selection;
    private final transient ContentReveal reveal = new ContentReveal(this);
    private final transient Consumer<String> openIssue;

    DayEntriesPanel(BiConsumer<Selection, WorklogEntry> logTime,
                    BiConsumer<Selection, WorklogEntry> deleteEntry, Consumer<String> openIssue) {
        super(new BorderLayout());
        this.logTime = logTime;
        this.deleteEntry = deleteEntry;
        this.openIssue = openIssue;
        setPreferredSize(new Dimension(JBUI.scale(320), 0));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, JBColor.border()));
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

    void display(Selection day, List<WorklogEntry> entries, boolean canChange) {
        boolean opening = selection == null;
        setSelection(day);
        removeAll();
        var content = new DayEntriesContent(day, canChange, this::clear, entry -> logTime.accept(day, entry),
                entry -> deleteEntry.accept(day, entry));
        add(content.header(() -> openIssue.accept(day.key())), BorderLayout.NORTH);
        add(content.entries(entries), BorderLayout.CENTER);
        add(content.footer(), BorderLayout.SOUTH);
        setVisible(true);
        if (opening) reveal.play(this);
        revalidate();
        repaint();
    }

    @Override protected void paintChildren(Graphics graphics) { reveal.paint(graphics, super::paintChildren); }

    record Selection(String key, LocalDate day) {}
}
