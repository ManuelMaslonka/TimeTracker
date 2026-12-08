package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;

import javax.swing.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueImageDeleteMenu {
    private IssueImageDeleteMenu() {}

    static void bind(JLabel label, JiraImageAttachment image, IssueDetailLocation location, Runnable reload) {
        var menu = new JPopupMenu();
        var delete = new JMenuItem(text("issue.image.delete"));
        delete.addActionListener(_ -> delete(label, image, location, reload));
        menu.add(delete);
        label.setComponentPopupMenu(menu);
    }

    private static void delete(JLabel label, JiraImageAttachment image, IssueDetailLocation location, Runnable reload) {
        if (location.disconnected()) return;
        String title = text("issue.image.delete");
        var choice = JOptionPane.showOptionDialog(label, text("issue.image.delete.confirm") + "\n" + image.filename(),
                title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new String[]{text("delete"), text("cancel")}, text("cancel"));
        if (choice != JOptionPane.OK_OPTION || location.disconnected()) return;
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                JiraConnection.require(location.site()).descriptions().deleteImage(image);
                return null;
            }, title, false, null);
            if (!location.disconnected() && label.isShowing()) reload.run();
        } catch (Exception _) {
            JOptionPane.showMessageDialog(label, text("issue.write.error"), title, JOptionPane.WARNING_MESSAGE);
        }
    }
}
