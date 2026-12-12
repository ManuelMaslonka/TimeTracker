package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogQueuePane extends JPanel {
    WorklogQueuePane(TimesheetSession session) {
        super(new BorderLayout());
        var status = session.view.status;
        var button = PluginButtons.button(text("worklog.queue.title"));
        button.setVisible(false);
        add(status, BorderLayout.CENTER);
        add(button, BorderLayout.EAST);
        var queue = session.display.pending;
        status.addPropertyChangeListener("text", _ -> updateButton(button, queue));
        button.addActionListener(_ -> WorklogQueuePopup.show(button, queue, session.requests::reload));
    }

    static void updateButton(JButton button, TimesheetPendingPreview queue) {
        button.setVisible(queue.saving() || !queue.problems.isEmpty());
        button.setText(queue.saving() ? WorklogQueueStatus.saving(queue.size()) : "⚠ " + text("worklog.queue.title"));
    }

}
