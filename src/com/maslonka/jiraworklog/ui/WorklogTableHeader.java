package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.function.IntFunction;

/** A day on two centered lines, its name above the date. */
final class WorklogTableHeader extends JPanel implements TableCellRenderer {
    private final JLabel name = new JLabel();
    private final JLabel date = new JLabel();
    private final transient IntFunction<Heading> headings;

    WorklogTableHeader(IntFunction<Heading> headings) {
        super(new GridBagLayout());
        this.headings = headings;
        setPreferredSize(new Dimension(0, JBUI.scale(43)));
        var line = new GridBagConstraints();
        line.gridx = 0;
        line.weightx = 1;
        line.fill = GridBagConstraints.HORIZONTAL;
        add(name, line);
        add(date, line);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        Heading heading = headings.apply(column);
        int space = heading.title().indexOf(' ');
        boolean day = column > 0 && column < table.getColumnCount() - 1 && space > 0;
        name.setText(day ? heading.title().substring(0, space) : heading.title());
        date.setText(day ? heading.title().substring(space + 1) : "");
        date.setVisible(day);
        for (var label : new JLabel[]{name, date}) {
            label.setFont(Look.small(table.getFont()));
            label.setForeground(heading.today() ? Look.KEY : Look.MUTED);
            label.setHorizontalAlignment(column == 0 ? SwingConstants.LEADING : SwingConstants.CENTER);
        }
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID),
                JBUI.Borders.empty(0, column == 0 ? 11 : 2)));
        setBackground(heading.marker().background(heading.weekend() ? TimelineColors.WEEKEND : TimelineColors.PANEL));
        setToolTipText(heading.tooltip());
        return this;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        // JTableHeader paints renderer components without laying out their children.
        doLayout();
    }

    record Heading(String title, String tooltip, boolean today, boolean weekend, WorklogDayMarker marker) {}
}
