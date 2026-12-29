package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.JPanel;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class EstimateComparison extends JPanel {
    private final JBLabel comparison = new JBLabel();
    private final EstimateBar bar = new EstimateBar();

    EstimateComparison() {
        super(new BorderLayout(0, JBUI.scale(3)));
        setOpaque(false);
        comparison.setFont(Look.small(comparison.getFont()));
        comparison.setForeground(Look.MUTED);
        setBorder(JBUI.Borders.empty(2, 6, 6, 6));
        add(bar, BorderLayout.CENTER);
        add(comparison, BorderLayout.SOUTH);
    }

    void show(Long actual, Long plan) {
        boolean comparable = actual != null && actual >= 0 && plan != null && plan > 0;
        if (comparable) {
            double ratio = (double) actual / (double) plan;
            String value = IssueTimeSummary.duration(actual) + " / " + IssueTimeSummary.duration(plan) + " · " + Math.round(100 * ratio) + "%";
            comparison.setText(value);
            bar.showRatio(ratio, value);
        } else {
            String reason = text(plan == null || plan <= 0 ? "issue.activity.no.plan" : "issue.activity.no.logged");
            comparison.setText(reason);
            bar.showRatio(0, reason);
        }
    }
}
