package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JComponent;
import javax.swing.JSplitPane;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

final class IssueSplitLayout {
    private IssueSplitLayout() {}

    static void install(IssueSplitPane pane, JComponent detail) {
        pane.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                if (pane.getRightComponent() != null) arrange(pane, false);
            }
        });
        pane.putClientProperty("jira.issue.detail", detail);
    }

    static void arrange(IssueSplitPane pane, boolean opening) {
        boolean horizontal = pane.placement == IssueDetailPlacement.RIGHT
                || pane.placement == IssueDetailPlacement.AUTO && pane.getWidth() >= JBUI.scale(880);
        int orientation = horizontal ? JSplitPane.HORIZONTAL_SPLIT : JSplitPane.VERTICAL_SPLIT;
        boolean changed = orientation != pane.getOrientation();
        if (changed) pane.setOrientation(orientation);
        if (opening || changed) {
            double ratio = horizontal ? 0.39 : 0.43;
            pane.setResizeWeight(ratio);
            pane.setDividerLocation(ratio);
        }
    }

    static void installDivider(JSplitPane pane) {
        pane.setUI(new BasicSplitPaneUI() {
            @Override public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override public void paint(Graphics graphics) {
                        var detail = (JComponent) pane.getClientProperty("jira.issue.detail");
                        graphics.setColor(detail != null ? detail.getBackground() : pane.getBackground());
                        graphics.fillRect(0, 0, getWidth(), getHeight());
                        graphics.setColor(com.intellij.ui.JBColor.border());
                        if (pane.getOrientation() == JSplitPane.HORIZONTAL_SPLIT) {
                            graphics.drawLine(getWidth() / 2, 0, getWidth() / 2, getHeight());
                        } else {
                            graphics.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
                        }
                    }
                };
            }
        });
        pane.setBorder(null);
    }
}
