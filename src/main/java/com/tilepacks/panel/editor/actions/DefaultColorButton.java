package com.tilepacks.panel.editor.actions;

import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** UI control that shows the pack's default color and opens a color picker to change it. */
public class DefaultColorButton extends PreviewButton {
    public static final String TOOLTIP =
            "<html>Default color for this pack's tiles. <br>New tiles you mark use this color.</html>";
    private static final float FONT_SIZE = 16f;

    private final ColorPickerManager colorPickerManager;
    private final Component anchor;
    private final Supplier<Integer> packId;
    private final BiConsumer<Integer, Color> onPicked;

    /**
     * @param anchor the component the color picker is positioned against
     * @param packId the pack being edited, or null when there is none
     * @param onPicked called with the pack the picker was opened for and the chosen color
     */
    public DefaultColorButton(ColorPickerManager colorPickerManager, Component anchor,
                              Supplier<Integer> packId, BiConsumer<Integer, Color> onPicked) {
        this.colorPickerManager = colorPickerManager;
        this.anchor = anchor;
        this.packId = packId;
        this.onPicked = onPicked;
        // Keeps the current font family and only changes the size
        setFont(getFont().deriveFont(FONT_SIZE));
        setToolTipText(TOOLTIP);
        // The theme's border would make the swatch look like it grows on focus
        setBorderPainted(false);
        addActionListener(event -> openColorPicker());
    }

    private void openColorPicker() {
        Integer selectedPackId = packId.get();
        if (selectedPackId == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            RuneliteColorPicker colorPicker = colorPickerManager.create(
                    SwingUtilities.windowForComponent(anchor), getColor(), "New Tile Color", false);
            colorPicker.setLocationRelativeTo(anchor);
            colorPicker.setOnClose(color -> {
                // The editor may have moved to another pack while the picker was open
                if (color != null && selectedPackId.equals(packId.get())) {
                    onPicked.accept(selectedPackId, color);
                }
            });
            colorPicker.setVisible(true);
        });
    }
}
