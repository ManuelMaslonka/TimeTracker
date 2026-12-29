package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;

final class TimelineColors {
    private TimelineColors() {}

    static final Color SURFACE = new JBColor(0xFFFFFF, 0x1E1F22);
    static final Color PANEL = new JBColor(0xF7F8FA, 0x25262A);
    static final Color NOW_DASH = new JBColor(0xB96570, 0xA65F69);
    static final Color NOW = new JBColor(0xB32739, 0xFF7884);
    static final Color GRID = new JBColor(0xDFE1E5, 0x393B41);
    static final Color WEEKEND = new JBColor(0xF9FAFB, 0x232428);
    static final Color DAY_OFF = new JBColor(0xF8F6FC, 0x27252F);
    static final Color TODAY = new JBColor(0xE7F1FF, 0x253447);
    static final Color RANGE_FILL = new JBColor(new Color(62, 114, 198, 60), new Color(112, 165, 255, 75));
    static final Color RANGE_BORDER = new JBColor(0x3569B1, 0x8BB7FB);
}
