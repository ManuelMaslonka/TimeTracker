package com.maslonka.jiraworklog.ui;

import javax.swing.Icon;
import javax.swing.JButton;

/** A button that keeps its look when the IDE theme changes. */
class FlatButton extends JButton {
    private FlatButtonUI.Kind kind;
    private java.awt.Color tone;

    FlatButton(String label, Icon icon) { this(label, icon, FlatButtonUI.Kind.OUTLINE); }

    FlatButton(String label, Icon icon, FlatButtonUI.Kind kind) {
        super(label, icon);
        kind(kind);
    }

    final void kind(FlatButtonUI.Kind kind) {
        this.kind = kind;
        setUI(new FlatButtonUI(kind));
    }

    final FlatButton tone(java.awt.Color color) {
        tone = color;
        setForeground(color);
        return this;
    }

    /** Swing calls this before the constructor has set the kind. */
    @Override public void updateUI() {
        if (kind == null) super.updateUI();
        else {
            setUI(new FlatButtonUI(kind));
            if (tone != null) setForeground(tone);
        }
    }
}
