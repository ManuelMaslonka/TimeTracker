package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import javax.swing.DefaultListSelectionModel;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraIssueSelectionTest {
    @Test
    public void keepsOnlyTheMostRecentlySelectedGroupHighlighted() {
        var active = new DefaultListSelectionModel();
        var future = new DefaultListSelectionModel();
        var watched = new DefaultListSelectionModel();
        JiraIssuesPanel.linkSelections(List.of(active, future, watched));

        active.setSelectionInterval(0, 0);
        future.setSelectionInterval(0, 0);
        assertTrue(active.isSelectionEmpty());
        assertEquals(0, future.getMinSelectionIndex());

        watched.setSelectionInterval(2, 2);
        assertTrue(future.isSelectionEmpty());
        assertEquals(2, watched.getMinSelectionIndex());

        watched.clearSelection();
        assertTrue(active.isSelectionEmpty() && future.isSelectionEmpty() && watched.isSelectionEmpty());
    }
}
