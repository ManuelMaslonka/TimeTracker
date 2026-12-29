package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

/** The icon, key and summary of an issue on two lines. */
final class WorklogIssueCell extends JPanel {
    private final JLabel icon = new JLabel();
    private final JLabel key = new JLabel();
    private final JLabel summary = new JLabel();

    WorklogIssueCell() {
        super(null);
        for (var label : new JLabel[]{icon, key, summary}) {
            label.putClientProperty("html.disable", true);
            add(label);
        }
    }

    Component show(WorklogReport.Issue issue, boolean selected, boolean focus) {
        icon.setIcon(JiraIssueIcons.type(issue.type()));
        key.setText(issue.key());
        key.setForeground(Look.KEY);
        key.setFont(Look.small(getFont()).deriveFont(Font.BOLD));
        summary.setText(issue.summary());
        summary.setForeground(Look.TEXT);
        summary.setFont(getFont());
        setBackground(selected ? Look.SELECTED : TimelineColors.SURFACE);
        setBorder(focus ? BorderFactory.createLineBorder(Look.KEY) : BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID));
        setToolTipText(text("issue.detail.details") + " · " + issue.key() + " · " + issue.summary());
        getAccessibleContext().setAccessibleName(issue.key() + ", " + issue.summary());
        return this;
    }

    @Override public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        // The table paints this component without laying out its children.
        int left = JBUI.scale(10);
        int text = left + icon.getPreferredSize().width + JBUI.scale(8);
        int first = key.getPreferredSize().height;
        int second = summary.getPreferredSize().height;
        int top = (height - first - second) / 2;
        icon.setBounds(left, top, icon.getPreferredSize().width, icon.getPreferredSize().height);
        key.setBounds(text, top, Math.max(0, width - text), first);
        summary.setBounds(text, top + first, Math.max(0, width - text - JBUI.scale(4)), second);
    }
}
