package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig.OverrideOpacityMode;

import javax.swing.JComboBox;
import java.awt.Dimension;
import java.util.function.Consumer;

/** UI control for the pack's border opacity mode. Only reports changes made by the user. */
public class BorderOpacityModeBox extends JComboBox<OverrideOpacityMode> {
    public static final String TOOLTIP =
            "<html>Controls the opacity of this pack's tile borders.<br>Off: tiles each use the opacity from their color.<br>All: every tile border uses the Border Opacity.<br>Cap: border opacity is lowered to the Border Opacity,<br>but never raised.</html>";

    private boolean updating;

    public BorderOpacityModeBox(Consumer<OverrideOpacityMode> onSelect) {
        super(OverrideOpacityMode.values());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        setToolTipText(TOOLTIP);
        addActionListener(event -> {
            OverrideOpacityMode mode = (OverrideOpacityMode) getSelectedItem();
            if (!updating && mode != null) {
                onSelect.accept(mode);
            }
        });
    }

    public void setMode(OverrideOpacityMode mode) {
        updating = true;
        try {
            setSelectedItem(mode);
        } finally {
            updating = false;
        }
    }
}
