package com.tilepacks.panel.editor.actions;

import java.util.function.Consumer;

/** UI control that draws the pack's tiles on the minimap. */
public class DrawOnMinimapCheckBox extends PackCheckBox {
    public DrawOnMinimapCheckBox(Consumer<Boolean> onToggle) {
        super("Draw tiles on minimap",
                "When checked, this pack's tiles are also drawn on the minimap.",
                onToggle);
    }
}
