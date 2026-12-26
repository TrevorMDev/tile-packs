package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import org.junit.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BorderOpacityModeButtonsTest {
    private final List<OverrideOpacityMode> reported = new ArrayList<>();
    private final BorderOpacityModeButtons buttons = new BorderOpacityModeButtons(reported::add);

    @Test
    public void clickingAModeReportsIt() {
        for (Component component : buttons.getComponents()) {
            ((JButton) component).doClick();
        }

        assertEquals(Arrays.asList(OverrideOpacityMode.values()), reported);
    }

    /** Opening a pack sets the mode, and that must not save it again. */
    @Test
    public void setModeDoesNotReportAChange() {
        for (OverrideOpacityMode mode : OverrideOpacityMode.values()) {
            buttons.setMode(mode);
        }

        assertTrue(reported.isEmpty());
    }
}
