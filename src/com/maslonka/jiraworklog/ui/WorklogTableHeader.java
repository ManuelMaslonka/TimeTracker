package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.IntFunction;

import static com.maslonka.jiraworklog.ui.WorklogHeaderColors.*;

final class WorklogTableHeader extends JPanel implements TableCellRenderer {
    private final JLabel title = new JLabel();
    private final JLabel sum = new JLabel();
    private final transient IntFunction<Heading> headings;

    WorklogTableHeader(IntFunction<Heading> headings) {
        super(new GridLayout(2, 1));
        this.headings = headings;
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER),
                JBUI.Borders.empty(5, 8)));
        setPreferredSize(new Dimension(0, JBUI.scale(46)));
        add(title);
        add(sum);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        Heading heading = headings.apply(column);
        int alignment = column >= 2 ? SwingConstants.TRAILING : SwingConstants.LEADING;
        Color text = heading.today() ? ACCENT : table.getTableHeader().getForeground();
        format(title, heading.title(), table.getFont().deriveFont(Font.PLAIN), text, alignment);
        format(sum, heading.sum(), table.getFont().deriveFont(Font.BOLD), text, alignment);
        sum.setIcon(heading.marker().icon());
        setBackground(heading.marker().background(WorklogHeaderColors.background(heading, table.getTableHeader().getBackground())));
        setToolTipText(heading.tooltip());
        return this;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        // JTableHeader paints renderer components without laying out their children.
        doLayout();
    }

    private static void format(JLabel label, String value, Font font, Color foreground, int alignment) {
        label.setText(value);
        label.setFont(font);
        label.setForeground(foreground);
        label.setHorizontalAlignment(alignment);
    }

    record Heading(String title, String sum, String tooltip, boolean today, boolean weekend, boolean total, WorklogDayMarker marker) {}
}
