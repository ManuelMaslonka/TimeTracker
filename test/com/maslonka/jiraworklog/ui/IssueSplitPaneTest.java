package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import java.awt.event.ComponentEvent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class IssueSplitPaneTest {
    @Test
    public void changesOrientationWithoutRecreatingTheIssueDetail() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var list = new JPanel();
            var detail = new JPanel();
            var pane = new IssueSplitPane(list, detail);
            assertNull(pane.getRightComponent());
            pane.setSize(1200, 700);
            pane.showDetail();
            assertEquals(JSplitPane.HORIZONTAL_SPLIT, pane.getOrientation());
            assertSame(list, pane.getLeftComponent());
            assertSame(detail, pane.getRightComponent());

            pane.setSize(560, 700);
            pane.dispatchEvent(new ComponentEvent(pane, ComponentEvent.COMPONENT_RESIZED));
            assertEquals(JSplitPane.VERTICAL_SPLIT, pane.getOrientation());
            assertSame(detail, pane.getBottomComponent());

            pane.setPlacement(IssueSplitPane.Placement.RIGHT);
            assertEquals(JSplitPane.HORIZONTAL_SPLIT, pane.getOrientation());
            pane.setPlacement(IssueSplitPane.Placement.BELOW);
            assertEquals(JSplitPane.VERTICAL_SPLIT, pane.getOrientation());
            assertSame(detail, pane.getBottomComponent());

            pane.closeDetail();
            assertNull(pane.getBottomComponent());
            assertEquals(0, pane.getDividerSize());
        });
    }
}
