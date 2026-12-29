package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WorklogConnectionPromptTest {
    @Test
    public void showsConnectionActionInTheEmptyReport() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var layout = (BorderLayout) panel.getLayout();
            var main = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            var views = (JPanel) ((BorderLayout) main.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            var prompt = (ConnectionWelcome) views.getComponent(2);
            var table = views.getComponent(0);

            panel.showConnectionSetup();
            assertTrue(prompt.isVisible());
            assertFalse(table.isVisible());
            assertTrue(WorklogSwingTestSupport.buttons(prompt, "Connect to Jira…").getFirst().isEnabled());

            panel.showReport(new WorklogReport(List.of()));
            assertFalse(prompt.isVisible());
            assertTrue(table.isVisible());
        });
    }
}
