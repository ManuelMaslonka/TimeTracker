package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JComponent;
import javax.swing.JSplitPane;
import java.awt.Dimension;

final class IssueSplitPane extends JSplitPane {
    private final JComponent detail;
    IssueDetailPlacement placement = IssueDetailPlacement.AUTO;

    IssueSplitPane(JComponent list, JComponent detail) {
        super(VERTICAL_SPLIT, true, list, null);
        this.detail = detail;
        setOpaque(false);

        list.setMinimumSize(new Dimension());
        detail.setMinimumSize(new Dimension());
        setDividerSize(0);
        IssueSplitLayout.install(this, detail);
    }

    void showDetail() {
        if (getRightComponent() == null) {
            setRightComponent(detail);
            setDividerSize(JBUI.scale(8));
            IssueSplitLayout.arrange(this, true);
        }
    }

    void closeDetail() {
        setRightComponent(null);
        setDividerSize(0);
    }

    void setPlacement(IssueDetailPlacement placement) {
        this.placement = placement;
        if (getRightComponent() != null) IssueSplitLayout.arrange(this, false);
    }

    @Override public void updateUI() { IssueSplitLayout.installDivider(this); }
}
