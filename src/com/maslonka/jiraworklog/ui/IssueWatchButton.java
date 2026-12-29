package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWatchButton extends FlatButton {
    private Boolean watching;

    IssueWatchButton() {
        super(null, null, FlatButtonUI.Kind.PLAIN);
        showState(null);
    }

    void showState(Boolean state) {
        watching = state;
        String label = text(Boolean.TRUE.equals(state) ? "issue.watch.stop" : "issue.watch.start");
        setIcon(Boolean.TRUE.equals(state) ? com.intellij.icons.AllIcons.Nodes.Favorite
                : com.intellij.icons.AllIcons.Nodes.NotFavoriteOnHover);
        PluginButtons.styleCompact(this, label);
        setEnabled(state != null);
    }

    void toggle(Project project, IssueDetailSession session, Runnable refreshLists) {
        var target = session.current;
        if (!isEnabled() || watching == null || target == null || target.disconnected()) return;
        boolean next = !watching;
        setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                JiraConnection.require(target.site()).issues().watch(target.issue().key(), next);
                return null;
            }

            @Override protected void done() {
                if (project.isDisposed() || target.disconnected()) return;
                try {
                    get();
                    if (target == session.current) showState(next);
                    refreshLists.run();
                } catch (InterruptedException _) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException _) {
                    if (target != session.current) return;
                    setEnabled(true);
                    session.view.footer.notice.setText(text("issue.watch.error"));
                }
            }
        }.execute();
    }
}
