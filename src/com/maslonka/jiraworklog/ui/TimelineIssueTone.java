package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;
import java.util.Locale;

record TimelineIssueTone(Color fill, Color edge) {
    private static final TimelineIssueTone BUG = tone(0xF8E6E7, 0x402E32, 0xD97579, 0xD97579);
    private static final TimelineIssueTone TASK = tone(0xE3ECFA, 0x2A3445, 0x6295E5, 0x6295E5);
    private static final TimelineIssueTone STORY = tone(0xE5F0E9, 0x2C3933, 0x6EAE83, 0x6EAE83);
    private static final TimelineIssueTone EPIC = tone(0xEAE9F8, 0x323143, 0x8D83D7, 0x8D83D7);
    private static final TimelineIssueTone OTHER = tone(0xE5E8ED, 0x363C46, 0x657286, 0xA1AEC2);

    static TimelineIssueTone forType(String type) {
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "bug" -> BUG;
            case "task", "sub-task", "subtask" -> TASK;
            case "story" -> STORY;
            case "epic" -> EPIC;
            default -> OTHER;
        };
    }

    private static TimelineIssueTone tone(int fill, int darkFill, int edge, int darkEdge) {
        return new TimelineIssueTone(new JBColor(fill, darkFill), new JBColor(edge, darkEdge));
    }
}
