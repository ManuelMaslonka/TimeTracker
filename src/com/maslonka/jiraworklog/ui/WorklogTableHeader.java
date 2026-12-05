package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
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

final class WorklogTableHeader extends JPanel implements TableCellRenderer {
    private static final Color BORDER = new JBColor(0xDBDFE5, 0x3B4047);
    private static final Color ACCENT = new JBColor(0x294D80, 0xB6D7FF);
    private static final Color TODAY = new JBColor(0xE2EEFE, 0x263C57);
    private static final Color WEEKEND = new JBColor(0xEFF1F4, 0x2A2D32);
    private static final Color TOTAL = new JBColor(0xE6EBF1, 0x303743);
    private final JLabel title = new JLabel();
    private final JLabel sum = new JLabel();
    private final IntFunction<Heading> headings;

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
        int alignment = column >= 2 ? SwingConstants.CENTER : SwingConstants.LEADING;
        Color text = heading.today() ? ACCENT : table.getTableHeader().getForeground();
        title.setText(heading.title());
        title.setFont(table.getFont().deriveFont(Font.PLAIN));
        title.setForeground(text);
        title.setHorizontalAlignment(alignment);
        sum.setText(heading.sum());
        sum.setFont(table.getFont().deriveFont(Font.BOLD));
        sum.setForeground(text);
        sum.setHorizontalAlignment(alignment);
        setBackground(heading.today() ? TODAY : heading.weekend() ? WEEKEND
                : heading.total() ? TOTAL : table.getTableHeader().getBackground());
        setToolTipText(heading.tooltip());
        return this;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        // JTableHeader paints renderer components without laying out their children.
        doLayout();
    }

    record Heading(String title, String sum, String tooltip, boolean today, boolean weekend, boolean total) {}
}
