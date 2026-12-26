package com.tilepacks.panel.editor;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.data.TilePack;
import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.panel.TilePacksContainerPanel;
import com.tilepacks.panel.editor.actions.BorderOpacityControl;
import com.tilepacks.panel.editor.actions.BorderOpacityModeButtons;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import org.junit.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;
import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class TilePackEditorPanelTest {
    private static final int PACK_ID = 10000;

    private final TilePackManager tilePackManager = mock(TilePackManager.class);
    private final TilePackEditorPanel panel = new TilePackEditorPanel(tilePackManager, mock(PointManager.class),
            mock(ColorPickerManager.class), new TilePacksConfig() { }, mock(TilePacksContainerPanel.class));

    @Test
    public void borderOpacityIsDisabledForAPackSavedWithModeOff() {
        open(OverrideOpacityMode.OFF);

        assertFalse(find(panel, BorderOpacityControl.class).isEnabled());
    }

    @Test
    public void switchingModesEnablesAndDisablesBorderOpacity() {
        open(OverrideOpacityMode.OFF);
        BorderOpacityControl borderOpacity = find(panel, BorderOpacityControl.class);

        click(OverrideOpacityMode.ALL);
        assertTrue(borderOpacity.isEnabled());
        verify(tilePackManager).updatePackOverrideOpacityMode(PACK_ID, OverrideOpacityMode.ALL);

        click(OverrideOpacityMode.OFF);
        assertFalse(borderOpacity.isEnabled());
        verify(tilePackManager).updatePackOverrideOpacityMode(PACK_ID, OverrideOpacityMode.OFF);

        click(OverrideOpacityMode.CAP);
        assertTrue(borderOpacity.isEnabled());
        verify(tilePackManager).updatePackOverrideOpacityMode(PACK_ID, OverrideOpacityMode.CAP);
    }

    @Test
    public void closingTheTipSavesTheDismissal() {
        open(OverrideOpacityMode.OFF);
        EditTipPanel tip = find(panel, EditTipPanel.class);
        assertTrue(tip.isVisible());

        find(tip, JButton.class).doClick();

        assertFalse(tip.isVisible());
        verify(tilePackManager).dismissEditTip();
    }

    @Test
    public void dismissedTipStaysHiddenWhenAPackOpens() {
        when(tilePackManager.isEditTipDismissed()).thenReturn(true);

        open(OverrideOpacityMode.OFF);

        assertFalse(find(panel, EditTipPanel.class).isVisible());
    }

    private void open(OverrideOpacityMode mode) {
        TilePack pack = new TilePack(PACK_ID, "Pack", "[]");
        pack.overrideOpacityMode = mode;
        when(tilePackManager.getTilePacks()).thenReturn(Collections.singletonMap(PACK_ID, pack));
        panel.setPack(pack);
    }

    private void click(OverrideOpacityMode mode) {
        for (Component component : find(panel, BorderOpacityModeButtons.class).getComponents()) {
            JButton button = (JButton) component;
            if (button.getText().equals(mode.toString())) {
                button.doClick();
                return;
            }
        }
        throw new AssertionError("No button for mode " + mode);
    }

    /** The panel keeps its controls private, so look them up in the component tree. */
    private static <T> T find(Container root, Class<T> type) {
        T found = search(root, type);
        if (found == null) {
            throw new AssertionError("No " + type.getSimpleName() + " in the panel");
        }
        return found;
    }

    private static <T> T search(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                T found = search((Container) child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
