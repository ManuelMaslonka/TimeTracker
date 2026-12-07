package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.maslonka.jiraworklog.i18n.Texts;
import java.util.function.Consumer;

final class WorklogTimeline extends JBScrollPane {
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE d.M.", Texts.locale());
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Color GRID = new JBColor(0xDBDFE5, 0x3A4048);
    private static final Color WEEKEND = new JBColor(0xF5F6F8, 0x26292D);
    private static final Color TODAY = new JBColor(0xE7F1FF, 0x253447);
    private static final Color TILE = new JBColor(0xDEEAE4, 0x27483E);
    private static final Color RANGE_FILL = new JBColor(new Color(62, 114, 198, 60), new Color(112, 165, 255, 75));
    private static final Color RANGE_BORDER = new JBColor(0x3569B1, 0x8BB7FB);
    private static final Color TILE_BORDER = new JBColor(0x467862, 0x70A991);

    private final Consumer<DayEntriesPanel.Selection> openDay;
    private final Consumer<TimelineLayout.Range> logRange;
    private final Consumer<TimelineLayout.Edit> editRange;
    private TimelineLayout.Edit editPreview;
    private final int dayWidth = JBUI.scale(155);
    private final int hourHeight = JBUI.scale(66);
    private final JPanel days = new JPanel(new GridLayout(1, 0));
    private final JPanel header = new JPanel(new GridLayout(1, 0));
    private WorklogPeriod displayedPeriod;

    WorklogTimeline(Consumer<DayEntriesPanel.Selection> openDay, Consumer<TimelineLayout.Range> logRange,
                    Consumer<TimelineLayout.Edit> editRange) {
        this.openDay = openDay;
        this.logRange = logRange;
        this.editRange = editRange;
        setViewportView(days);
        setColumnHeaderView(header);
        setRowHeaderView(new HourLabels());
        getVerticalScrollBar().setUnitIncrement(hourHeight / 2);
        getHorizontalScrollBar().setUnitIncrement(dayWidth / 2);
        getAccessibleContext().setAccessibleName(text("timesheet.timeline"));
    }

    void showReport(WorklogPeriod period, WorklogReport report) {
        Point previous = getViewport().getViewPosition();
        editPreview = null;
        days.removeAll();
        header.removeAll();
        var dates = period.start().datesUntil(period.end()).toList();
        var columns = dates.stream().map(day -> TimelineLayout.blocks(report, day)).toList();
        boolean newPeriod = !period.equals(displayedPeriod);
        displayedPeriod = period;
        for (int i = 0; i < dates.size(); i++) {
            LocalDate day = dates.get(i);
            header.add(dayHeader(day, report));
            days.add(new DayColumn(day, columns.get(i)));
        }

        days.setPreferredSize(new Dimension(dayWidth * dates.size(), timelineHeight()));
        header.setPreferredSize(new Dimension(dayWidth * dates.size(), JBUI.scale(48)));
        var hours = getRowHeader().getView();
        hours.setPreferredSize(new Dimension(JBUI.scale(48), timelineHeight()));
        hours.repaint();
        getViewport().setViewPosition(previous);
        revalidate();
        repaint();
        if (newPeriod) {
            SwingUtilities.invokeLater(() -> {
                if (period.equals(displayedPeriod)) {
                    getViewport().setViewPosition(new Point(0, 8 * hourHeight));
                }
            });
        }
    }

    private int timelineHeight() { return 24 * hourHeight; }

    private JPanel dayHeader(LocalDate day, WorklogReport report) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GRID),
                JBUI.Borders.empty(3, 10)));
        panel.setBackground(headerBackground(day));
        var date = new JBLabel(dateFormat.format(day));
        date.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        panel.add(date);
        var total = report.total(day);
        JBLabel label = new JBLabel(total.seconds() == 0 ? "0h" : total.exact());
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label);
        return panel;
    }

    private Color headerBackground(LocalDate day) {
        if (day.equals(LocalDate.now(WorklogPeriod.ZONE))) {
            return TODAY;
        }
        if (day.getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue()) {
            return WEEKEND;
        }
        return header.getBackground();
    }

    private final class DayColumn extends JPanel {
        private final LocalDate day;
        private final java.util.List<TimelineLayout.Block> blocks;
        private int anchorY = -1;
        private TimelineLayout.Range range;

        DayColumn(LocalDate day, java.util.List<TimelineLayout.Block> blocks) {
            super(null);
            this.day = day;
            this.blocks = blocks;
            if (day.getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue()) {
                setBackground(WEEKEND);
            }
            for (var block : blocks) {
                add(tile(block.slot()));
            }
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            installRangeSelection();
        }

        private void installRangeSelection() {
            var drag = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    beginRange(event);
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    updateRange(event);
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    finishRange(event);
                }
            };
            addMouseListener(drag);
            addMouseMotionListener(drag);
        }

        private void beginRange(MouseEvent event) {
            if (SwingUtilities.isLeftMouseButton(event)) {
                anchorY = event.getY();
            }
        }

        private void updateRange(MouseEvent event) {
            if (anchorY < 0) {
                return;
            }
            if (Math.abs(event.getY() - anchorY) < JBUI.scale(4)) {
                range = null;
            } else {
                range = TimelineLayout.snapRange(day, minuteAt(anchorY), minuteAt(event.getY()));
            }
            repaint();
        }

        private void finishRange(MouseEvent event) {
            if (anchorY < 0 || !SwingUtilities.isLeftMouseButton(event)) {
                return;
            }
            TimelineLayout.Range selected = range == null ? null
                    : TimelineLayout.snapRange(day, minuteAt(anchorY), minuteAt(event.getY()));
            range = null;
            anchorY = -1;
            repaint();
            if (selected != null) {
                logRange.accept(selected);
            }
        }

        private JButton tile(TimelineLayout.Slot slot) {
            var entry = slot.entry();
            var issue = slot.issue();
            var start = entry.started().atZoneSameInstant(WorklogPeriod.ZONE);
            String time = TIME.format(start) + " – " + TIME.format(start.plusSeconds(entry.duration().seconds()));
            JButton button = new JButton(issue.key() + " · " + entry.duration().exact());
            button.setHorizontalAlignment(SwingConstants.LEADING);
            button.setVerticalAlignment(SwingConstants.TOP);
            button.setContentAreaFilled(false);
            button.setOpaque(true);
            button.setBackground(TILE);
            button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, TILE_BORDER),
                    JBUI.Borders.empty(4, 5)));
            button.setToolTipText(issue.key() + " · " + time + " · " + issue.summary());
            button.getAccessibleContext().setAccessibleName(issue.key() + ", " + time + ", " + issue.summary());
            if (day.equals(entry.day())) {
                boolean canResize = !start.plusSeconds(entry.duration().seconds()).toInstant()
                        .isAfter(day.plusDays(1).atStartOfDay(WorklogPeriod.ZONE).toInstant());
                var drag = new TileDrag(button, slot, canResize);
                button.addMouseListener(drag);
                button.addMouseMotionListener(drag);
                button.addActionListener(event -> {
                    if (!drag.moved) {
                        openDay.accept(new DayEntriesPanel.Selection(issue.key(), entry.day()));
                    }
                });
            } else {
                button.addActionListener(event -> openDay.accept(new DayEntriesPanel.Selection(issue.key(), entry.day())));
            }
            return button;
        }

        private int minuteAt(int y) {
            return Math.round((float) y * 60 / hourHeight);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(GRID);
            graphics.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
            for (int y = 0; y < getHeight(); y += hourHeight) {
                graphics.drawLine(0, y, getWidth(), y);
            }
        }

        @Override
        protected void paintChildren(Graphics graphics) {
            super.paintChildren(graphics);
            var highlight = editPreview != null && day.equals(editPreview.range().day()) ? editPreview.range() : range;
            if (highlight != null) {
                int y = highlight.from() * hourHeight / 60;
                int height = (highlight.until() - highlight.from()) * hourHeight / 60;
                graphics.setColor(RANGE_FILL);
                graphics.fillRect(1, y, getWidth() - 3, height);
                graphics.setColor(RANGE_BORDER);
                graphics.drawRect(1, y, getWidth() - 3, height);
                graphics.drawString(timeAt(highlight.from()) + " – " + timeAt(highlight.until()), JBUI.scale(5), y + JBUI.scale(13));
            }
        }

        private String timeAt(int minute) {
            return minute == TimelineLayout.MINUTES_PER_DAY ? "24:00"
                    : TIME.format(java.time.LocalTime.ofSecondOfDay(minute * 60L));
        }

        @Override
        public void doLayout() {
            for (int i = 0; i < blocks.size(); i++) {
                var block = blocks.get(i);
                int left = getWidth() * block.lane() / block.lanes();
                int right = getWidth() * (block.lane() + 1) / block.lanes();
                int y = block.slot().from() * hourHeight / 60;
                int bottom = block.slot().until() * hourHeight / 60;
                getComponent(i).setBounds(left + 2, y + 1, Math.max(1, right - left - 4), Math.max(1, bottom - y - 2));
            }
        }
    }

    private final class TileDrag extends MouseAdapter {
        private final JButton button;
        private final TimelineLayout.Slot slot;
        private final boolean canResize;
        private Point anchor;
        private boolean resize;
        private boolean moved;

        TileDrag(JButton button, TimelineLayout.Slot slot, boolean canResize) {
            this.button = button;
            this.slot = slot;
            this.canResize = canResize;
        }

        private boolean onBottomEdge(MouseEvent event) {
            return canResize && event.getY() >= button.getHeight() - JBUI.scale(6);
        }

        @Override
        public void mouseMoved(MouseEvent event) {
            button.setCursor(Cursor.getPredefinedCursor(onBottomEdge(event) ? Cursor.S_RESIZE_CURSOR : Cursor.MOVE_CURSOR));
        }

        @Override
        public void mousePressed(MouseEvent event) {
            if (SwingUtilities.isLeftMouseButton(event)) {
                anchor = SwingUtilities.convertPoint(button, event.getPoint(), days);
                resize = onBottomEdge(event);
                moved = false;
            }
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            if (anchor == null) {
                return;
            }
            Point point = SwingUtilities.convertPoint(button, event.getPoint(), days);
            if (!moved && anchor.distance(point) < JBUI.scale(4)) {
                return;
            }
            moved = true;
            button.getModel().setArmed(false);
            if (resize) {
                editPreview = TimelineLayout.resize(slot, Math.round((float) point.y * 60 / hourHeight));
            } else {
                int width = Math.max(1, days.getWidth());
                int x = Math.clamp(point.x, 0, width - 1);
                int index = x * displayedPeriod.days() / width;
                int delta = Math.round((float) (point.y - anchor.y) * 60 / hourHeight);
                editPreview = TimelineLayout.move(slot, displayedPeriod.start().plusDays(index), delta);
            }
            days.repaint();
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (anchor == null || !SwingUtilities.isLeftMouseButton(event)) {
                return;
            }
            anchor = null;
            var selected = editPreview;
            editPreview = null;
            days.repaint();
            if (moved) {
                SwingUtilities.invokeLater(() -> {
                    moved = false;
                    if (selected != null) {
                        editRange.accept(selected);
                    }
                });
            }
        }
    }

    private final class HourLabels extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(getForeground());
            for (int hour = 0; hour < 24; hour++) {
                graphics.drawString(hour + ":00", JBUI.scale(5), hour * hourHeight + JBUI.scale(13));
            }
        }
    }
}
