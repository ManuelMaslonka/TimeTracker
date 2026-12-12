package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueComment;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.assertEquals;

public class CommentSortTest {
    @Test
    public void sortsByInstantInBothDirectionsAndKeepsUndatedCommentsLast() {
        var older = new IssueComment("A", "2026-12-12T10:00:00.000+0200", "");
        var newer = new IssueComment("B", "2026-12-12T09:30:00Z", "");
        var undated = new IssueComment("C", "", "");
        var comments = List.of(undated, newer, older);
        assertEquals(List.of(older, newer, undated), CommentSort.order(comments, false));
        assertEquals(List.of(newer, older, undated), CommentSort.order(comments, true));
    }
}
