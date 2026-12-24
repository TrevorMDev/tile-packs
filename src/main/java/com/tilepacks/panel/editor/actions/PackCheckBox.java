package com.tilepacks.panel.editor.actions;

import net.runelite.client.ui.FontManager;

import javax.swing.JCheckBox;
import java.util.function.Consumer;

/** Shared styling and behaviour for the editor checkboxes. */
public abstract class PackCheckBox extends JCheckBox {
    protected PackCheckBox(String text, String tooltip, Consumer<Boolean> onToggle) {
        super(text);
        setFont(FontManager.getRunescapeFont());
        setOpaque(false);
        setFocusable(false);
        setAlignmentX(LEFT_ALIGNMENT);
        setToolTipText(tooltip);
        // Action listeners only fire for user clicks, not for setSelected
        addActionListener(event -> onToggle.accept(isSelected()));
    }
}
