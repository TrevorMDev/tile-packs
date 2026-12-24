package com.tilepacks.panel.editor.actions;

import java.util.function.Consumer;

/** UI control that draws every tile of the pack in its default color. */
public class UseForAllCheckBox extends PackCheckBox {
    public UseForAllCheckBox(Consumer<Boolean> onToggle) {
        super("Use for all",
                "<html>When checked, every tile in this pack is drawn in the<br>pack's default color instead of its own color.</html>",
                onToggle);
    }
}
