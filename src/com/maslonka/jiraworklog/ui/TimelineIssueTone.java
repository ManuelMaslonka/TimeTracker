package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import java.awt.Color;
import java.util.Locale;

record TimelineIssueTone(Color fill, Color edge) {
    private static final TimelineIssueTone BUG = tone(0xFCF1ED, 0x3D2F2D, 0xB76A55, 0xE2A18E);
    private static final TimelineIssueTone TASK = tone(0xEBF3FC, 0x28384A, 0x527DB1, 0x91B6EB);
    private static final TimelineIssueTone STORY = tone(0xEAF5EE, 0x293D35, 0x46805D, 0x83B99A);
    private static final TimelineIssueTone EPIC = tone(0xF3EDF9, 0x382F49, 0x8056AC, 0xCAA6F3);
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
