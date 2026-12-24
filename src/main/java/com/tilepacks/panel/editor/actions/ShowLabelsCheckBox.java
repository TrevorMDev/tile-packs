package com.tilepacks.panel.editor.actions;

import java.util.function.Consumer;

/** UI control that shows or hides the pack's tile labels. */
public class ShowLabelsCheckBox extends PackCheckBox {
    public ShowLabelsCheckBox(Consumer<Boolean> onToggle) {
        super("Show labels",
                "When checked, this pack's tile labels are shown in the game world.",
                onToggle);
    }
}
