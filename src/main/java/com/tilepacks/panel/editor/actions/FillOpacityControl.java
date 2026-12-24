package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig;

import javax.swing.SpinnerNumberModel;
import java.util.function.BiConsumer;

/** UI control for the pack's tile fill opacity (0-255). */
public class FillOpacityControl extends SliderSpinnerControl {
    public static final String TOOLTIP =
            "<html>How opaque the tile fill is for this pack<br>(0 = invisible, 255 = solid).<br>Fill color control coming soon.</html>";
    private static final int MAX = TilePacksConfig.MAX_FILL_OPACITY;

    public FillOpacityControl(BiConsumer<Number, Boolean> onChange) {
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
