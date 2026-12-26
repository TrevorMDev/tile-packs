package com.tilepacks.panel.editor.actions;

import org.junit.Test;

import javax.swing.JSlider;
import javax.swing.JSpinner;
import java.awt.Component;

import static org.junit.Assert.assertEquals;

public class SliderSpinnerControlTest {
    @Test
    public void disablingTheRowDisablesSliderAndSpinner() {
        SliderSpinnerControl control = new BorderOpacityControl((value, debounce) -> { });

        control.setEnabled(false);
        assertInputsEnabled(control, false);

        control.setEnabled(true);
        assertInputsEnabled(control, true);
    }

    private static void assertInputsEnabled(SliderSpinnerControl control, boolean enabled) {
        int inputs = 0;
        for (Component child : control.getComponents()) {
            if (child instanceof JSlider || child instanceof JSpinner) {
                assertEquals(child.getClass().getSimpleName(), enabled, child.isEnabled());
                inputs++;
            }
        }
        assertEquals(2, inputs);
    }
}
