package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig;

import javax.swing.SpinnerNumberModel;
import java.util.function.BiConsumer;

/** UI control for the pack's tile border width. */
public class BorderWidthControl extends SliderSpinnerControl {
    public static final String TOOLTIP = "Width of the tile border in pixels for this pack.";
    // The slider counts half pixel steps
    private static final double STEP = 0.5;
    private static final double MAX = TilePacksConfig.MAX_BORDER_WIDTH;

    public BorderWidthControl(BiConsumer<Number, Boolean> onChange) {
        super(new SpinnerNumberModel(0.0, 0.0, MAX, STEP), "0.0#", STEP, TOOLTIP, onChange);
    }

    public void setValue(double value) {
        show(Math.max(0, Math.min(MAX, value)));
    }

    @Override
    protected Number fromSteps(int steps) {
        return steps * STEP;
    }
}
