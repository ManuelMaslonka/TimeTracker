package com.maslonka.jiraworklog.ui;


import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;

final class WorklogSwingTestSupport {
    private WorklogSwingTestSupport() {}

    static void drag(Component target, int y, int endX, int endY) {
        int x = 8;
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_PRESSED, 1, 0,
                x, y, 1, false, MouseEvent.BUTTON1));
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_DRAGGED, 2,
                MouseEvent.BUTTON1_DOWN_MASK, endX, endY, 0, false));
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_RELEASED, 3, 0,
                endX, endY, 1, false, MouseEvent.BUTTON1));
    }

    static String headerSum(WorklogTable table, int column) {
        var header = (JPanel) table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                table, table.getColumnName(column), false, false, -1, column);
        header.setBounds(0, 0, table.getColumnModel().getColumn(column).getWidth(),
                header.getPreferredSize().height);
        var total = (JLabel) header.getComponent(1);
        assertTrue(total.getHeight() > 0);
        return total.getText();
    }

    static JLabel renderedCell(WorklogTable table, int row, int column) {
        return (JLabel) table.prepareRenderer(table.getCellRenderer(row, column), row, column);
    }

    static List<JButton> buttons(Component component, String text) {
        List<JButton> result = new ArrayList<>();
        if (component instanceof JButton button && (text.equals(button.getText()) || text.isEmpty() && button.getText() == null)) {
            result.add(button);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(buttons(child, text));
            }
        }
        return result;
    }
}
