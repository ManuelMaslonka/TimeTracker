package com.maslonka.jiraworklog.ui;

import javax.swing.Icon;
import javax.swing.JToggleButton;

final class FlatToggle extends JToggleButton {
    private FlatButtonUI.Kind kind;

    FlatToggle(String label, Icon icon, FlatButtonUI.Kind kind) {
        super(label, icon);
        this.kind = kind;
        updateUI();
    }

    @Override public void updateUI() {
        if (kind == null) super.updateUI();
        else setUI(new FlatButtonUI(kind));
    }
}
