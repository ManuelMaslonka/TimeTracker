package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ui.JBColor;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import com.maslonka.jiraworklog.i18n.Texts;
import java.util.List;
import java.util.function.BiConsumer;

final class WorklogTable extends JBTable {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d.M.");

    private record HoverCell(int row, int column) {}

    private final Timer plusDelay = new Timer(500, event -> showHoverPlus());
    private HoverCell hoverTarget;
    private HoverCell visiblePlus;
    private WorklogPeriod period;
    private final ReportTableModel worklogs = new ReportTableModel();

    WorklogTable(WorklogPeriod period, BiConsumer<Integer, Integer> openDay) {
        this.period = period;
        setModel(worklogs);
        plusDelay.setRepeats(false);
        setCellSelectionEnabled(true);
        setRowHeight(JBUI.scale(30));
        setIntercellSpacing(new Dimension(0, 0));
        setShowGrid(false);
        setFillsViewportHeight(true);
        setDefaultRenderer(Object.class, new WorklogCell());
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setDefaultRenderer(new WorklogTableHeader(this::heading));
        getAccessibleContext().setAccessibleName(text("timesheet"));
        setAutoResizeMode(AUTO_RESIZE_OFF);
        var mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1) {
                    openDay.accept(rowAtPoint(event.getPoint()), columnAtPoint(event.getPoint()));
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                int row = rowAtPoint(event.getPoint());
                int column = columnAtPoint(event.getPoint());
                setCursor((column == 0 && issueAt(row) != null) || isWorklogCell(row, column)
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                HoverCell target = isWorklogCell(row, column) && issueAt(row).entries().stream()
                        .noneMatch(entry -> entry.day().equals(day(column))) ? new HoverCell(row, column) : null;
                if (!java.util.Objects.equals(target, hoverTarget)) {
                    clearHover();
                    hoverTarget = target;
                    if (target != null) {
                        plusDelay.restart();
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                clearHover();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        String action = "ris.tasks.openDay";
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), action);
        getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                openDay.accept(getSelectedRow(), getSelectedColumn());
            }
        });
    }

    void clearHover() {
        plusDelay.stop();
        HoverCell previous = visiblePlus;
        visiblePlus = null;
        hoverTarget = null;
        if (previous != null) {
            repaint(getCellRect(previous.row(), previous.column(), false));
        }
    }

    private void showHoverPlus() {
        if (hoverTarget != null) {
            visiblePlus = hoverTarget;
            repaint(getCellRect(visiblePlus.row(), visiblePlus.column(), false));
        }
    }

    void showPeriod(WorklogPeriod period) {
        clearHover();
        this.period = period;
        worklogs.report = new WorklogReport(List.of());
        worklogs.fireTableStructureChanged();
        getEmptyText().setText("");
        getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(135));
        getColumnModel().getColumn(1).setPreferredWidth(JBUI.scale(320));
        for (int i = 2; i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setPreferredWidth(JBUI.scale(isTotal(i) ? 96 : 78));
        }
        getTableHeader().repaint();
    }

    void showReport(WorklogReport report) {
        clearHover();
        worklogs.report = report;
        worklogs.fireTableDataChanged();
        getEmptyText().setText(text("no.worklogs.in.this.period"));
        var metric = getFontMetrics(getFont().deriveFont(Font.BOLD));
        int longest = report.issues().stream().mapToInt(issue -> metric.stringWidth(issue.key())).max().orElse(0);
        var keyColumn = getColumnModel().getColumn(0);
        int preferred = Math.min(JBUI.scale(225), longest + JBUI.scale(20));
        keyColumn.setPreferredWidth(Math.max(keyColumn.getPreferredWidth(), preferred));
        getTableHeader().repaint();
    }

    private WorklogTableHeader.Heading heading(int column) {
        String title = worklogs.getColumnName(column);
        if (column < 2) {
            return new WorklogTableHeader.Heading(title, "", null, false, false, false);
        }
        LocalDate date = isDay(column) ? day(column) : null;
        var total = worklogs.report.total(date);
        String tooltip = total.seconds() == 0 ? null : text("total.label") + total.exact();
        return new WorklogTableHeader.Heading(title, total.decimalHours(), tooltip,
                isToday(column), isWeekend(column), isTotal(column));
    }

    private boolean isTotal(int column) { return column == worklogs.getColumnCount() - 1; }

    private boolean isToday(int column) {
        return isDay(column) && day(column).equals(LocalDate.now(WorklogPeriod.ZONE));
    }

    private boolean isWeekend(int column) {
        return isDay(column) && day(column).getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue();
    }

    WorklogReport.Issue issueAt(int row) {
        return row < 0 || row >= worklogs.report.issues().size() ? null : worklogs.report.issues().get(row);
    }

    List<WorklogEntry> entriesFor(String key, LocalDate day) {
        return worklogs.report.issues().stream().filter(issue -> issue.key().equals(key))
                .flatMap(issue -> issue.entries().stream()).filter(entry -> entry.day().equals(day))
                .sorted(java.util.Comparator.comparing(entry -> entry.started().toInstant())).toList();
    }

    boolean isDay(int column) { return column >= 2 && column < worklogs.getColumnCount() - 1; }
    LocalDate day(int column) { return period.start().plusDays(column - 2); }

    boolean isWorklogCell(int row, int column) {
        return row >= 0 && row < worklogs.report.issues().size() && isDay(column);
    }

    private final class WorklogCell extends DefaultTableCellRenderer {
        private final Color today = new JBColor(0xEDF5FF, 0x233349);
        private final Color weekend = new JBColor(0xF5F6F8, 0x282B30);
        private final Color totals = new JBColor(0xEDF1F6, 0x2C333D);
        private final Color alternate = new JBColor(0xF8F9FB, 0x202327);
        private final Color plus = new JBColor(0x546F8C, 0x9BB0C8);
        private final javax.swing.border.Border padding = JBUI.Borders.empty(0, 9);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            boolean emphasized = column == 0 || isTotal(column) || isToday(column) && !"".equals(value);
            cell.setFont(table.getFont().deriveFont(emphasized ? Font.BOLD : Font.PLAIN));
            cell.setHorizontalAlignment(column >= 2 ? CENTER : LEADING);
            cell.setBorder(focus ? BorderFactory.createCompoundBorder(cell.getBorder(), padding) : padding);
            if (!selected) {
                cell.setForeground(table.getForeground());
                cell.setBackground(background(row, column));
            }
            renderCellText(cell, value, selected, row, column);
            return cell;
        }

        private void renderCellText(JLabel cell, Object value, boolean selected, int row, int column) {
            if (column == 0) {
                if (!selected) cell.setForeground(JBColor.namedColor("Link.activeForeground",
                        new JBColor(0x1750AB, 0x7AA7FA)));
                cell.setToolTipText(text("issue.detail.details") + " · " + value);
            } else if (column == 1) {
                cell.setToolTipText(value.toString());
            } else if (visiblePlus != null && visiblePlus.row() == row && visiblePlus.column() == column) {
                cell.setText("+");
                if (!selected) {
                    cell.setForeground(plus);
                }
                cell.setToolTipText(text("log.time.label"));
            } else if (column >= 2 && value instanceof String hours && !hours.isEmpty()) {
                cell.setToolTipText(worklogs.durationAt(row, column).exact());
            } else {
                cell.setToolTipText(null);
            }
        }

        private Color background(int row, int column) {
            if (isTotal(column)) {
                return totals;
            }
            if (isToday(column)) {
                return today;
            }
            if (isWeekend(column)) {
                return weekend;
            }
            return row % 2 == 0 ? WorklogTable.this.getBackground() : alternate;
        }
    }

    private final class ReportTableModel extends AbstractTableModel {
        private WorklogReport report = new WorklogReport(List.of());

        @Override public int getRowCount() { return report.issues().size(); }
        @Override public int getColumnCount() { return period.days() + 3; }

        @Override
        public String getColumnName(int column) {
            if (isDay(column)) {
                LocalDate date = day(column);
                return date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Texts.locale()) + " " + date.format(DATE);
            }
            return switch (column) {
                case 0 -> text("issue");
                case 1 -> text("summary");
                default -> text("total");
            };
        }

        @Override
        public String getValueAt(int index, int column) {
            if (column >= 2) {
                return durationAt(index, column).decimalHours();
            }
            var row = report.issues().get(index);
            return column == 0 ? row.key() : row.summary();
        }

        private WorklogDuration durationAt(int index, int column) {
            LocalDate date = isDay(column) ? day(column) : null;
            return report.issues().get(index).total(date);
        }
    }
}
