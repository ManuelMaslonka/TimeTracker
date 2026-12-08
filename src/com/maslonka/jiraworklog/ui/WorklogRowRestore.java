package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import java.util.function.Supplier;

final class WorklogRowRestore {
    private WorklogRowRestore() {}

    static Runnable capture(WorklogTable table, Supplier<WorklogPeriod> period, String key) {
        var originalPeriod = period.get();
        return () -> {
            if (!period.get().equals(originalPeriod)) return;
            for (int row = 0; row < table.getRowCount(); row++) {
                var issue = table.issueAt(row);
                if (issue != null && issue.key().equals(key)) {
                    table.changeSelection(row, 0, false, false);
                    table.scrollRectToVisible(table.getCellRect(row, 0, true));
                    table.requestFocusInWindow();
                    return;
                }
            }
        };
    }

}
