package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;
import java.util.Locale;

record TimelineIssueTone(Color fill, Color edge) {
    private static final TimelineIssueTone BUG = tone(0xF9E2DE, 0x51302E, 0xB34C43, 0xEA958B);
    private static final TimelineIssueTone TASK = tone(0xDDEBFB, 0x243D5B, 0x4275AE, 0x92BAF1);
    private static final TimelineIssueTone STORY = tone(0xE2ECE2, 0x29443A, 0x46805D, 0x83B99A);
    private static final TimelineIssueTone EPIC = tone(0xEBE3F8, 0x45345F, 0x8056AC, 0xCAA6F3);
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
