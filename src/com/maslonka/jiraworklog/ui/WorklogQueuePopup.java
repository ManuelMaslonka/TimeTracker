package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogQueuePopup {
    static void show(JButton button, TimesheetPendingPreview queue, Runnable reload) {
        var menu = new JPopupMenu();
        var rows = new DefaultListModel<String>();
        boolean first = true;
        for (var write : queue.writes()) {
            rows.addElement(text(first ? "saving.changes.to.jira" : "worklog.queue.waiting") + " · " + WorklogQueueStatus.describe(write));
            first = false;
        }
        queue.problems.forEach(rows::addElement);
        var scroll = new JBScrollPane(new JList<>(rows));
        scroll.setPreferredSize(JBUI.size(470, Math.min(220, Math.max(50, rows.size() * 25))));
        menu.add(scroll);
        var refresh = new JMenuItem(text("refresh"));
        refresh.setEnabled(!queue.saving());
        refresh.addActionListener(_ -> reload.run());
        menu.add(refresh);
        if (!queue.problems.isEmpty()) menu.add(dismiss(button, queue));
        menu.show(button, 0, -menu.getPreferredSize().height);
    }

    private static JMenuItem dismiss(JButton button, TimesheetPendingPreview queue) {
        var item = new JMenuItem(text("worklog.queue.dismiss"));
        item.addActionListener(_ -> {
            queue.problems.clear();
            WorklogQueuePane.updateButton(button, queue);
        });
        return item;
    }
}
