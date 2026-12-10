package com.maslonka.jiraworklog.ui;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

public class ProgressFolderNodeTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void listsTheWholeTaskFolderAndExpandsNestedDirectories() throws Exception {
        folder.newFolder("attachments");
        var nested = folder.newFile("attachments/screenshot.png").toPath();
        var note = folder.newFile("03-progress.md").toPath();
        var root = new ProgressFolderNode(folder.getRoot().toPath());
        assertEquals(2, root.getChildCount());
        var directory = (ProgressFolderNode) root.getChildAt(0);
        assertEquals("attachments", directory.toString());
        assertEquals(nested, ((ProgressFolderNode) directory.getChildAt(0)).path());
        assertEquals(note, ((ProgressFolderNode) root.getChildAt(1)).path());
    }
}
