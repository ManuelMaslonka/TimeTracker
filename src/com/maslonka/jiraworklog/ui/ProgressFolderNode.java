package com.maslonka.jiraworklog.ui;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;

final class ProgressFolderNode extends DefaultMutableTreeNode {
    private transient boolean loaded;

    ProgressFolderNode(Path path) { super(path, isFolder(path)); }

    Path path() { return (Path) getUserObject(); }

    @Override public String toString() { return path().getFileName().toString(); }

    @Override public int getChildCount() {
        loadChildren();
        return super.getChildCount();
    }

    @Override public TreeNode getChildAt(int index) {
        loadChildren();
        return super.getChildAt(index);
    }

    private void loadChildren() {
        if (loaded || !getAllowsChildren()) return;
        loaded = true;
        File[] entries = path().toFile().listFiles();
        if (entries == null) return;
        Arrays.stream(entries).map(File::toPath)
                .sorted(Comparator.comparing((Path path) -> !isFolder(path)).thenComparing(Path::getFileName))
                .map(ProgressFolderNode::new).forEach(this::add);
    }

    private static boolean isFolder(Path path) { return Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS); }
}
