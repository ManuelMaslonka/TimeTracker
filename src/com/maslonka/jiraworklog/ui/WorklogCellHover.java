package com.maslonka.jiraworklog.ui;

import javax.swing.Timer;
import java.util.Objects;

final class WorklogCellHover {
    private record HoverCell(int row, int column) {}

    private final WorklogTable table;
    private final Timer plusDelay = new Timer(500, _ -> showHoverPlus());
    private HoverCell hoverTarget;
    private HoverCell visiblePlus;

    WorklogCellHover(WorklogTable table) {
        this.table = table;
        plusDelay.setRepeats(false);
    }

    void update(int row, int column, boolean showAdd) {
        var target = showAdd ? new HoverCell(row, column) : null;
        if (Objects.equals(target, hoverTarget)) return;
        clearHover();
        hoverTarget = target;
        if (target != null) plusDelay.restart();
    }

    boolean visibleAt(int row, int column) {
        return visiblePlus != null && visiblePlus.row() == row && visiblePlus.column() == column;
    }

    void clearHover() {
        plusDelay.stop();
        HoverCell previous = visiblePlus;
        visiblePlus = null;
        hoverTarget = null;
        if (previous != null) {
            table.repaint(table.getCellRect(previous.row(), previous.column(), false));
        }
    }

    private void showHoverPlus() {
        if (hoverTarget != null) {
            visiblePlus = hoverTarget;
            table.repaint(table.getCellRect(visiblePlus.row(), visiblePlus.column(), false));
        }
    }

}
