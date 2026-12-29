package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressTable extends JBTable {
    ProgressTable(ProgressTableModel model) {
        super(model);
        setRowHeight(Math.max(JBUI.scale(28), getFontMetrics(getFont()).getHeight() + JBUI.scale(8)));
        setShowGrid(false);
        setIntercellSpacing(new java.awt.Dimension());
        getTableHeader().setReorderingAllowed(false);
        getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(136));
        var heading = new DefaultTableCellRenderer();
        heading.setBorder(JBUI.Borders.empty(5, 6));
        heading.setBackground(new JBColor(0xEEF0F3, 0x25282C));
        heading.setForeground(JBColor.foreground());
        getTableHeader().setDefaultRenderer(heading);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getAccessibleContext().setAccessibleName(text("local.tasks"));
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private double fraction;

            @Override protected void paintComponent(java.awt.Graphics graphics) {
                super.paintComponent(graphics);
                if (fraction < 0) return;
                int gap = JBUI.scale(6);
                int width = Math.max(0, getWidth() - 2 * gap);
                int y = getHeight() - JBUI.scale(3);
                graphics.setColor(JBColor.border());
                graphics.fillRect(gap, y, width, JBUI.scale(2));
                graphics.setColor(getForeground());
                graphics.fillRect(gap, y, (int) (width * fraction), JBUI.scale(2));
            }

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                var state = model.rowAt(source.convertRowIndexToModel(row)).state();
                fraction = -1;
                if (!focus) setBorder(JBUI.Borders.empty(0, 6));
                setToolTipText(getText());
                setForeground(selected ? source.getSelectionForeground() : source.getForeground());
                if (column == 2 && !state.steps().isEmpty()) {
                    fraction = (double) state.steps().stream().filter(step -> "done".equals(step.status())).count()
                            / state.steps().size();
                    if (fraction == 1) setText("✓ " + value);
                }
                if (!selected && column == 2) {
                    cell.setForeground(switch (state.progressTone()) {
                        case COMPLETE -> new JBColor(0x17623C, 0x7BD5A6);
                        case ACTIVE -> new JBColor(0x235DB0, 0x8CB9FA);
                        case WAITING -> new JBColor(0x805600, 0xE9BE69);
                        case BLOCKED -> new JBColor(0xA62332, 0xFA8892);
                    });
                }
                return cell;
            }
        });

    }
}
