package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorklogToolbarTest {
    @Test
    public void choosesTheViewAndThePeriodIndependently() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var controls = new TimesheetControls();
            var commands = (JPanel) WorklogToolbar.create(controls).getComponent(0);
            var timeline = (JToggleButton) ((JPanel) commands.getComponent(0)).getComponent(1);
            var month = (JToggleButton) ((JPanel) commands.getComponent(1)).getComponent(1);
            int[] periods = {0};
            controls.mode.addActionListener(_ -> periods[0]++);

            timeline.doClick(0);
            assertEquals(WorklogPeriod.Mode.WEEK, controls.mode.getSelectedItem());
            month.doClick(0);
            assertEquals(TimesheetViewMode.TIMELINE, controls.view.getSelectedItem());
            assertEquals(WorklogPeriod.Mode.MONTH, controls.mode.getSelectedItem());
            assertTrue(timeline.isSelected() && month.isSelected());

            month.doClick(0);
            assertTrue("the chosen one stays chosen", month.isSelected());
            assertEquals("and the period is not loaded again", 1, periods[0]);
        });
    }
}
