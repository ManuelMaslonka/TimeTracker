package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import org.junit.Test;

import javax.swing.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class IssueWorklogTabTest {
    @Test
    public void enablesWorklogChangesOnlyForTheCurrentUsersSelectedEntry() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var started = OffsetDateTime.parse("2026-12-07T10:00:00+01:00");
            var own = new IssueWorklog("1", "Sam", "sam", started, 3600, true);
            var other = new IssueWorklog("2", "Alex", "alex", started, 1800, false);
            var changed = new ArrayList<IssueWorklog>();
            var tab = IssueWorklogTab.create(List.of(own, other), new JButton("Log time"), changed::add, changed::add);
            var layout = (java.awt.BorderLayout) tab.getLayout();
            var toolbar = (JPanel) layout.getLayoutComponent(java.awt.BorderLayout.NORTH);
            var scroll = (JScrollPane) layout.getLayoutComponent(java.awt.BorderLayout.CENTER);
            var table = (JTable) scroll.getViewport().getView();
            var edit = (JButton) toolbar.getComponent(1);
            var delete = (JButton) toolbar.getComponent(2);
            table.setRowSelectionInterval(1, 1);
            assertTrue(!edit.isEnabled() && !delete.isEnabled());
            table.setRowSelectionInterval(0, 0);
            assertTrue(edit.isEnabled() && delete.isEnabled());
            edit.doClick(0);
            delete.doClick(0);
            assertEquals(List.of(own, own), changed);
        });
    }

}
