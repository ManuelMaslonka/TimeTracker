package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;

final class WorklogHeaderColors {
    private WorklogHeaderColors() {}

    static final Color BORDER = new JBColor(0xDBDFE5, 0x3B4047);
    static final Color ACCENT = new JBColor(0x294D80, 0xB6D7FF);
    static final Color TODAY = new JBColor(0xE2EEFE, 0x263C57);
    static final Color WEEKEND = new JBColor(0xEFF1F4, 0x2A2D32);
    static final Color TOTAL = new JBColor(0xE6EBF1, 0x303743);

    static Color background(WorklogTableHeader.Heading heading, Color fallback) {
        if (heading.today()) return TODAY;
        if (heading.weekend()) return WEEKEND;
        return heading.total() ? TOTAL : fallback;
    }
}
