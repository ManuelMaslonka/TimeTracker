package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JComboBox;
import java.awt.Dimension;

final class ToolbarComboSizing {
    private ToolbarComboSizing() {}

    static void fit(JComboBox<?> combo) {
        var metrics = combo.getFontMetrics(combo.getFont());
        int textWidth = 0;
        for (int i = 0; i < combo.getItemCount(); i++) {
            textWidth = Math.max(textWidth, metrics.stringWidth(String.valueOf(combo.getItemAt(i))));
        }
        var preferred = combo.getPreferredSize();
        combo.setPreferredSize(new Dimension(Math.max(preferred.width, textWidth + JBUI.scale(48)),
                Math.max(preferred.height, JBUI.scale(28))));
    }
}
