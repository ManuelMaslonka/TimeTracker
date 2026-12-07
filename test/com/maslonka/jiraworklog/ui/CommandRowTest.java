package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

import static org.junit.Assert.assertTrue;

public class CommandRowTest {
    @Test
    public void wrapsActionsAtNarrowWidthsAndReservesSpaceForBothRows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var commands = new JPanel(new CommandRow());
            var first = new JButton("First");
            var second = new JButton("Second");
            for (var button : new JButton[]{first, second}) {
                button.setPreferredSize(new Dimension(95, 25));
                commands.add(button);
            }
            commands.setSize(300, 100);
            int wideHeight = commands.getPreferredSize().height;
            commands.setSize(120, 100);
            int narrowHeight = commands.getPreferredSize().height;
            commands.doLayout();
            assertTrue(narrowHeight > wideHeight);
            assertTrue(second.getY() > first.getY());
            assertTrue(second.getY() + second.getHeight() <= narrowHeight);
        });
    }
}
