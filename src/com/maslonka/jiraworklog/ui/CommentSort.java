package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueComment;
import javax.swing.JButton;
import java.util.List;
import java.util.Comparator;
import java.time.Instant;
import java.util.function.Consumer;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class CommentSort {
    private static final String KEY = "jira.worklog.comments.newest";

    static boolean newest() { return PropertiesComponent.getInstance().getBoolean(KEY, true); }

    static JButton control(Consumer<Boolean> render) {
        var sort = PluginButtons.button(label(newest()));
        sort.addActionListener(_ -> {
            boolean next = !newest();
            PropertiesComponent.getInstance().setValue(KEY, next, true);
            sort.setText(label(next));
            render.accept(next);
        });
        render.accept(newest());
        return sort;
    }

    private static String label(boolean newest) {
        return (newest ? "↓ " : "↑ ") + text(newest ? "issue.comments.newest" : "issue.comments.oldest");
    }

    static List<IssueComment> order(List<IssueComment> comments, boolean newest) {
        Comparator<Instant> dates = newest ? Comparator.reverseOrder() : Comparator.naturalOrder();
        var chronological = Comparator.comparing((IssueComment comment) -> IssueTimestamp.instant(comment.created()),
                Comparator.nullsLast(dates));
        return comments.stream().sorted(chronological).toList();
    }

}
