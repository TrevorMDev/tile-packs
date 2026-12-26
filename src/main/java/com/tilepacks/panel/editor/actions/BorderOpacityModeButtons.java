package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * UI control for the pack's border opacity mode. Only reports changes made by the user.
 * <p>
 * One button per mode instead of a dropdown, so every choice is visible and takes a single click.
 */
public class BorderOpacityModeButtons extends JPanel {
    public static final String TOOLTIP =
            "<html>Controls the opacity of this pack's tile borders.<br>Off: tiles each use the opacity from their color.<br>All: every tile border uses the Border Opacity.<br>Cap: border opacity is lowered to the Border Opacity,<br>but never raised.</html>";

    private final Map<OverrideOpacityMode, JButton> buttons = new EnumMap<>(OverrideOpacityMode.class);

    public BorderOpacityModeButtons(Consumer<OverrideOpacityMode> onSelect) {
        super(new GridLayout(1, 0, 1, 0));
        setOpaque(false);

        for (OverrideOpacityMode mode : OverrideOpacityMode.values()) {
            JButton button = new JButton(mode.toString());
            button.setFont(FontManager.getRunescapeFont());
            button.setFocusable(false);
            button.setToolTipText(TOOLTIP);
            button.addActionListener(event -> {
                setMode(mode);
                onSelect.accept(mode);
            });
            buttons.put(mode, button);
            add(button);
        }
    }

    /** Highlights the mode without reporting it as a user change. */
    public void setMode(OverrideOpacityMode selected) {
        buttons.forEach((mode, button) -> {
            boolean active = mode == selected;
            Color fill = active ? ColorScheme.BRAND_ORANGE : InputStyle.BACKGROUND;
            button.setBackground(fill);
            button.putClientProperty(InputStyle.KEY, "borderColor: " + InputStyle.hex(fill));
            button.setForeground(active ? Color.BLACK : ColorScheme.LIGHT_GRAY_COLOR);
        });
    }
}
