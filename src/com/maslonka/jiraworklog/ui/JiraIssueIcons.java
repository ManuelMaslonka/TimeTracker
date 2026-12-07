package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;

import javax.swing.Icon;
import java.util.Locale;

final class JiraIssueIcons {
    static final Icon STATUS = AllIcons.Actions.ListChanges;

    private JiraIssueIcons() {}

    static Icon type(String type) {
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "bug" -> AllIcons.General.Error;
            case "epic" -> AllIcons.Nodes.Favorite;
            case "story" -> AllIcons.Actions.ListFiles;
            case "sub-task", "subtask" -> AllIcons.Vcs.Branch;
            case "task" -> AllIcons.Actions.Checked;
            default -> AllIcons.FileTypes.Text;
        };
    }
}
