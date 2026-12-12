package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.DayOff;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class DaysOffPicker extends JPanel {
    private final DefaultListModel<DayOff> days = new DefaultListModel<>();

    DaysOffPicker(Project project, List<DayOff> initial, java.time.LocalDate fixedDate) {
        super(new BorderLayout(0, JBUI.scale(4)));
        days.addAll(initial.stream().sorted(Comparator.comparing(DayOff::date)).toList());
        var list = new JBList<>(days);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> owner, Object value, int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(owner, DayOffLabels.row((DayOff) value), index, selected, focus);
            }
        });
        list.getAccessibleContext().setAccessibleName(text("capacity.holidays"));
        var scroll = new JBScrollPane(list);
        scroll.setPreferredSize(JBUI.size(330, 100));
        add(scroll, BorderLayout.CENTER);
        var actions = new JPanel(new CommandRow());
        var add = PluginButtons.button(text("capacity.day.add"), AllIcons.General.Add);
        var edit = PluginButtons.button(text("edit"), AllIcons.Actions.Edit);
        var remove = PluginButtons.button(text("delete"), AllIcons.General.Remove);
        add.addActionListener(_ -> change(project, list, -1, fixedDate));
        edit.addActionListener(_ -> change(project, list, list.getSelectedIndex(), fixedDate));
        remove.addActionListener(_ -> days.remove(list.getSelectedIndex()));
        list.addListSelectionListener(_ -> { edit.setEnabled(!list.isSelectionEmpty()); remove.setEnabled(edit.isEnabled()); });
        for (var button : List.of(edit, remove)) button.setEnabled(false);
        for (var button : List.of(add, edit, remove)) actions.add(button);
        add(actions, BorderLayout.SOUTH);
    }

    private void change(Project project, JBList<DayOff> list, int index, java.time.LocalDate fixedDate) {
        var entry = DayOffDialog.edit(project, index < 0 ? null : days.get(index), fixedDate);
        if (entry == null) return;
        if (index >= 0) days.remove(index);
        int target = 0;
        while (target < days.size() && !days.get(target).date().isAfter(entry.date())) target++;
        days.add(target, entry);
        list.setSelectedIndex(target);
        list.ensureIndexIsVisible(target);
    }

    List<DayOff> entries() { return Collections.list(days.elements()); }
}
