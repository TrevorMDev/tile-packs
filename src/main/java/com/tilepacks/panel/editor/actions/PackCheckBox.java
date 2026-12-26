package com.tilepacks.panel.editor.actions;

import net.runelite.client.ui.FontManager;

import javax.swing.JCheckBox;
import javax.swing.border.EmptyBorder;
import java.util.function.Consumer;

/** Shared styling and behaviour for the editor checkboxes. */
public abstract class PackCheckBox extends JCheckBox {
    // The box is drawn by the theme and ignores setBackground, so it has to be styled
    private static final String BOX_STYLE = String.format(
            "icon.background: %1$s; icon.selectedBackground: %1$s;"
                    + "icon.borderColor: %1$s; icon.selectedBorderColor: %1$s;"
                    + "icon.hoverBackground: %2$s; icon.hoverSelectedBackground: %2$s;"
                    + "icon.pressedBackground: %2$s; icon.pressedSelectedBackground: %2$s",
            InputStyle.hex(InputStyle.BACKGROUND), InputStyle.hex(InputStyle.HOVER_BACKGROUND));
    // The theme pads the box inside its icon. The negative left inset lines the box up with the section text.
    private static final int LEFT_INSET = -3;

    protected PackCheckBox(String text, String tooltip, Consumer<Boolean> onToggle) {
        super(text);
        setFont(FontManager.getRunescapeFont());
        putClientProperty(InputStyle.KEY, BOX_STYLE);
        setBorder(new EmptyBorder(2, LEFT_INSET, 2, 2));
        setOpaque(false);
        setFocusable(false);
        setAlignmentX(LEFT_ALIGNMENT);
        setToolTipText(tooltip);
        // Action listeners only fire for user clicks, not for setSelected
        addActionListener(event -> onToggle.accept(isSelected()));
    }
}
