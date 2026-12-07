package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import java.awt.Graphics;
import static com.maslonka.jiraworklog.i18n.Texts.text;
import javax.swing.JSplitPane;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

final class IssueSplitPane extends JSplitPane {
    private final JComponent detail;
    private Placement placement = Placement.AUTO;

    enum Placement {
        AUTO("issue.layout.auto"), RIGHT("issue.layout.right"), BELOW("issue.layout.below");

        private final String label;
        Placement(String label) { this.label = label; }
        @Override public String toString() { return text(label); }
    }

    IssueSplitPane(JComponent list, JComponent detail) {
        super(VERTICAL_SPLIT, true, list, null);
        this.detail = detail;
        setOpaque(false);

        list.setMinimumSize(new Dimension());
        detail.setMinimumSize(new Dimension());
        setDividerSize(0);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                if (getRightComponent() != null) arrange(false);
            }
        });
    }

    void showDetail() {
        if (getRightComponent() == null) {
            setRightComponent(detail);
            setDividerSize(JBUI.scale(8));
            arrange(true);
        }
    }

    void closeDetail() {
        setRightComponent(null);
        setDividerSize(0);
    }

    void setPlacement(Placement placement) {
        this.placement = placement;
        if (getRightComponent() != null) arrange(false);
    }

    @Override public void updateUI() {
        setUI(new BasicSplitPaneUI() {
            @Override public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override public void paint(Graphics graphics) {
                        graphics.setColor(IssueSplitPane.this.detail.getBackground());
                        graphics.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
        setBorder(null);
    }

    private void arrange(boolean opening) {
        int orientation = switch (placement) {
            case RIGHT -> HORIZONTAL_SPLIT;
            case BELOW -> VERTICAL_SPLIT;
            case AUTO -> getWidth() >= JBUI.scale(880) ? HORIZONTAL_SPLIT : VERTICAL_SPLIT;
        };
        boolean changed = orientation != getOrientation();
        if (changed) setOrientation(orientation);
        if (opening || changed) {
            double ratio = orientation == HORIZONTAL_SPLIT ? 0.39 : 0.43;
            setResizeWeight(ratio);
            setDividerLocation(ratio);
        }
    }
}
