package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBList;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerResults extends JBList<IssuePickerRow> {
    final IssuePickerGroups groups = new IssuePickerGroups(this);

    IssuePickerResults() {
        super(new DefaultListModel<>());
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setVisibleRowCount(10);
        setCellRenderer(new IssuePickerRenderer());
        getAccessibleContext().setAccessibleName(text("jira.search.results"));
    }

    IssueMatch selected() {
        var row = getSelectedValue();
        return row == null ? null : row.issue();
    }

    void confirmOnDoubleClick(FormDialog dialog) {
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                int index = getSelectedIndex();
                if (event.getClickCount() == 2 && selected() != null
                        && getCellBounds(index, index).contains(event.getPoint())) {
                    dialog.close(com.intellij.openapi.ui.DialogWrapper.OK_EXIT_CODE);
                }
            }
        });
    }
}
