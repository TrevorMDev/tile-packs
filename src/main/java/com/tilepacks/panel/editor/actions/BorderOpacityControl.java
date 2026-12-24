package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig;

import javax.swing.SpinnerNumberModel;
import java.util.function.BiConsumer;

/** UI control for the pack's border opacity (0-100). */
public class BorderOpacityControl extends SliderSpinnerControl {
    public static final String TOOLTIP =
            "<html>The opacity (0-100) used by the Border Opacity Mode<br>for this pack.</html>";
    private static final int MAX = TilePacksConfig.MAX_OVERRIDE_OPACITY;

    public BorderOpacityControl(BiConsumer<Number, Boolean> onChange) {
        super(new SpinnerNumberModel(0, 0, MAX, 1), "0", 1, TOOLTIP, onChange);
    }

    public void setValue(int value) {
        show(Math.max(0, Math.min(MAX, value)));
    }

    @Override
    protected Number fromSteps(int steps) {
        return steps;
    }
}
