package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;

final class TimelineColors {
    private TimelineColors() {}

    static final Color GRID = new JBColor(0xDBDFE5, 0x3A4048);
    static final Color WEEKEND = new JBColor(0xF5F6F8, 0x26292D);
    static final Color TODAY = new JBColor(0xE7F1FF, 0x253447);
    static final Color TILE = new JBColor(0xDEEAE4, 0x27483E);
    static final Color RANGE_FILL = new JBColor(new Color(62, 114, 198, 60), new Color(112, 165, 255, 75));
    static final Color RANGE_BORDER = new JBColor(0x3569B1, 0x8BB7FB);
    static final Color TILE_BORDER = new JBColor(0x467862, 0x70A991);
}
