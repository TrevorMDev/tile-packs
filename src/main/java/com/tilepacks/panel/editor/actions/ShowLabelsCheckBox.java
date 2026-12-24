package com.tilepacks.panel.editor.actions;

import java.util.function.Consumer;

/** UI control that shows or hides the pack's tile labels. */
public class ShowLabelsCheckBox extends PackCheckBox {
    public ShowLabelsCheckBox(Consumer<Boolean> onToggle) {
        super("Show labels",
                "When checked, all tile labels are shown.",
                onToggle);
    }
}
