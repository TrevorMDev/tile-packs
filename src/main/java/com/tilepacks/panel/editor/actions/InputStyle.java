package com.tilepacks.panel.editor.actions;

import net.runelite.client.ui.ColorScheme;

import java.awt.Color;

/**
 * Shared look of the editor inputs.
 * <p>
 * The theme gives inputs the same gray as the section boxes, so they are lightened here. It also draws a near
 * black border at rest which turns light on focus or hover, making an input look like it grows. So the resting
 * border takes the fill color, and the highlight stays 1px inside the same footprint.
 */
final class InputStyle {
    static final Color BACKGROUND = ColorScheme.DARKER_GRAY_HOVER_COLOR;
    static final Color HOVER_BACKGROUND = ColorScheme.MEDIUM_GRAY_COLOR;
    /** Client property read by the theme, for the parts of a component that have no Swing setter. */
    static final String KEY = "FlatLaf.style";

    private InputStyle() {
    }

    static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
