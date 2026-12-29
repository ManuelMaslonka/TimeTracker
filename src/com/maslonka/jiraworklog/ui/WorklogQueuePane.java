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
        setBackground(TimelineColors.PANEL);
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, TimelineColors.GRID), com.intellij.util.ui.JBUI.Borders.empty(5, 14)));
        status.setIcon(Look.dot(() -> session.controls.add.isEnabled() ? Look.GREEN : Look.AMBER));
        status.setIconTextGap(com.intellij.util.ui.JBUI.scale(8));
        for (var label : new javax.swing.JLabel[]{status, session.view.count}) {
            label.setFont(Look.small(label.getFont()));
            label.setForeground(Look.MUTED);
        }
        var end = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING, com.intellij.util.ui.JBUI.scale(8), 0));
        end.setOpaque(false);
        end.add(button);
        end.add(session.view.count);
        add(status, BorderLayout.CENTER);
        add(end, BorderLayout.EAST);
        var queue = session.display.pending;
        status.addPropertyChangeListener("text", _ -> updateButton(button, queue));
        button.addActionListener(_ -> WorklogQueuePopup.show(button, queue, session.requests::reload));
    }

    static void updateButton(JButton button, TimesheetPendingPreview queue) {
        button.setVisible(queue.saving() || !queue.problems.isEmpty());
        button.setText(queue.saving() ? WorklogQueueStatus.saving(queue.size()) : "⚠ " + text("worklog.queue.title"));
    }

}
