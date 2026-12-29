package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressTable extends JBTable {
    static final int PHASE = 1;
    static final int STEPS = 2;
    static final int TOTAL = 3;

    static Color phaseColor(String phase) {
        return switch (phase) {
            case "analysis" -> new JBColor(0x235DB0, 0x8CB9FA);
            case "plan" -> new JBColor(0x805600, 0xE9BE69);
            case "implement" -> new JBColor(0x7044A9, 0xBC9BF7);
            case "verify" -> new JBColor(0x186E73, 0x6AC3C6);
            case "review", "done" -> new JBColor(0x17623C, 0x7BD5A6);
            default -> Look.MUTED;
        };
    }

    ProgressTable(ProgressTableModel model) {
        super(model);
        setRowHeight(Math.max(JBUI.scale(47), getFontMetrics(getFont()).getHeight() + JBUI.scale(8)));
        setShowGrid(false);
        setIntercellSpacing(new Dimension());
        setBackground(TimelineColors.SURFACE);
        getTableHeader().setReorderingAllowed(false);
        int[] widths = {110, 110, 142, 80};
        for (int i = 0; i < widths.length; i++) getColumnModel().getColumn(i).setPreferredWidth(JBUI.scale(widths[i]));
        getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                     boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, false, false, row, column);
                setFont(Look.small(table.getFont()));
                setForeground(Look.MUTED);
                setBackground(TimelineColors.SURFACE);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID), JBUI.Borders.empty(11, 10)));
                return this;
            }
        });
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getAccessibleContext().setAccessibleName(text("local.tasks"));
        setDefaultRenderer(Object.class, new Cell(model));
    }

    private static final class Cell extends DefaultTableCellRenderer {
        private final ProgressTableModel model;
        private double fraction;
        private boolean badge;

        Cell(ProgressTableModel model) {
            this.model = model;
            putClientProperty("html.disable", true);
        }

        @Override public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                                 boolean focus, int row, int column) {
            super.getTableCellRendererComponent(source, value, selected, false, row, column);
            var state = model.rowAt(source.convertRowIndexToModel(row)).state();
            badge = column == PHASE;
            fraction = column == STEPS ? state.steps().stream().filter(step -> "done".equals(step.status())).count()
                    / (double) Math.max(1, state.steps().size()) : -1;
            setToolTipText(column == STEPS || column == TOTAL
                    ? state.progress() + " · " + text("current.step") + ": " + state.currentStep() : String.valueOf(value));
            getAccessibleContext().setAccessibleName(getText());
            setFont(badge || column == 0 ? Look.small(source.getFont()).deriveFont(column == 0 ? Font.BOLD : Font.PLAIN) : source.getFont());
            setForeground(badge ? phaseColor(state.phase()) : column == 0 ? Look.KEY : column == TOTAL ? switch (state.progressTone()) {
                case BLOCKED -> Look.RED;
                case WAITING, ACTIVE, COMPLETE -> Look.TEXT;
            } : Look.TEXT);
            setBackground(selected ? Look.SELECTED : TimelineColors.SURFACE);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID),
                    JBUI.Borders.empty(0, badge ? 16 : 10)));
            return this;
        }

        @Override public boolean isOpaque() { return false; }

        @Override protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            int left = JBUI.scale(10);
            if (badge) {
                int height = JBUI.scale(22);
                Look.round(g, left, (getHeight() - height) / 2, getWidth() - left - JBUI.scale(4), height, Look.TINT, null);
            }
            if (fraction >= 0) {
                Look.bar(g, left, (getHeight() - JBUI.scale(5)) / 2, getWidth() - left, JBUI.scale(5), fraction, Look.GREEN);
            } else super.paintComponent(g);
        }
    }
}
