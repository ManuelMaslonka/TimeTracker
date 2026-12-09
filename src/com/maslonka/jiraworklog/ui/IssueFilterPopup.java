package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.Set;
import java.util.function.Function;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueFilterPopup {
    private IssueFilterPopup() {}

    static void show(JButton anchor, Set<String> values, Set<String> selected, Runnable changed, Runnable refresh,
                     Function<String, Icon> optionIcon) {
        var popup = new JPopupMenu();
        popup.setLightWeightPopupEnabled(false);
        popup.setLayout(new BorderLayout());
        var choices = new JPanel();
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));
        var all = PluginButtons.button(text("dashboard.filter.all"));
        all.addActionListener(_ -> { selected.clear(); changed.run(); popup.setVisible(false); });
        choices.add(all);
        for (String value : values) {
            var row = new JPanel(new BorderLayout());
            var choice = new JCheckBox(value, selected.contains(value));
            var icon = new JLabel(optionIcon.apply(value));
            icon.setBorder(JBUI.Borders.emptyRight(8));
            choice.addActionListener(_ -> {
                if (choice.isSelected()) selected.add(value); else selected.remove(value);
                changed.run();
            });
            row.add(choice, BorderLayout.CENTER);
            row.add(icon, BorderLayout.EAST);
            choices.add(row);
        }
        var scroll = new JBScrollPane(choices);
        scroll.getVerticalScrollBar().setUnitIncrement(JBUI.scale(22));
        var size = choices.getPreferredSize();
        scroll.setPreferredSize(new java.awt.Dimension(
                Math.clamp((long) size.width + JBUI.scale(20), JBUI.scale(180), JBUI.scale(360)),
                Math.min(JBUI.scale(260), size.height)));
        popup.add(scroll, BorderLayout.CENTER);
        var reload = PluginButtons.button(text("refresh"), AllIcons.Actions.Refresh);
        reload.addActionListener(_ -> { popup.setVisible(false); refresh.run(); });
        popup.add(reload, BorderLayout.SOUTH);
        popup.show(anchor, 0, anchor.getHeight());
    }
}
