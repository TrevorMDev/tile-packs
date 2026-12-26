package com.tilepacks.panel.list.pack.actions;

import com.tilepacks.data.TilePack;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.panel.list.pack.actions.HotkeyLabel;
import net.runelite.client.config.Keybind;
import net.runelite.client.ui.FontManager;
import org.junit.Assert;
import org.junit.Test;

import java.awt.Font;
import java.awt.event.KeyEvent;
import java.io.InputStream;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Key names are given as the symbols macOS produces, so these tests behave the same on every OS. */
public class HotkeyLabelTest {
    // Space, Enter, Tab, Backspace, Left, Shift, Control, Option, Command, then the other named keys
    private static final String MAC_SYMBOLS =
            "\u2423\u23ce\u21e5\u232b\u2190\u21e7\u2303\u2325\u2318"
                    + "\u2326\u238b\u2327\u21ea\u2191\u2192\u2193\u2196\u2198\u21de\u21df\u2399\u2328";

    @Test
    public void reportedSymbolsAreShownAsWords() {
        Assert.assertEquals("Space", HotkeyLabel.toDisplayText("\u2423"));
        assertEquals("Enter", HotkeyLabel.toDisplayText("\u23ce"));
        assertEquals("Tab", HotkeyLabel.toDisplayText("\u21e5"));
        assertEquals("Backspace", HotkeyLabel.toDisplayText("\u232b"));
        assertEquals("Left", HotkeyLabel.toDisplayText("\u2190"));
        assertEquals("Shift", HotkeyLabel.toDisplayText("\u21e7"));
        assertEquals("Ctrl", HotkeyLabel.toDisplayText("\u2303"));
        assertEquals("Option", HotkeyLabel.toDisplayText("\u2325"));
        assertEquals("Cmd", HotkeyLabel.toDisplayText("\u2318"));
    }

    @Test
    public void everySymbolInAComboIsReplaced() {
        assertEquals("Cmd+Shift+Space", HotkeyLabel.toDisplayText("\u2318+\u21e7+\u2423"));
        assertEquals("Ctrl+Option+Left", HotkeyLabel.toDisplayText("\u2303+\u2325+\u2190"));
        assertEquals("NumPad +", HotkeyLabel.toDisplayText("\u2328 +"));
    }

    @Test
    public void textWithoutSymbolsIsUnchanged() {
        assertEquals("Ctrl+Shift+F1", HotkeyLabel.toDisplayText("Ctrl+Shift+F1"));
        assertEquals("Space", HotkeyLabel.toDisplayText("Space"));
    }

    @Test
    public void theRunescapeFontCanDrawEveryReplacement() throws Exception {
        // The raw font file, because FontManager's font can fall back to system fonts on some OSes
        try (InputStream in = FontManager.class.getResourceAsStream("runescape.ttf")) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            for (char symbol : MAC_SYMBOLS.toCharArray()) {
                String text = HotkeyLabel.toDisplayText(String.valueOf(symbol));
                assertEquals("Can't draw the text for U+" + Integer.toHexString(symbol),
                        -1, font.canDisplayUpTo(text));
            }
        }
    }

    @Test
    public void labelAndTooltipShowTheWords() {
        TilePack pack = new TilePack(10000, "Pack", "[]");
        pack.hotkey = new Keybind(KeyEvent.VK_SPACE, 0) {
            @Override
            public String toString() {
                return "\u2318+\u2423"; // what macOS returns for Cmd+Space
            }
        };
        TilePackManager tilePackManager = mock(TilePackManager.class);
        when(tilePackManager.getTilePacks()).thenReturn(Collections.singletonMap(10000, pack));

        HotkeyLabel label = new HotkeyLabel(tilePackManager, 10000);

        assertEquals("Cmd+Space", label.getText());
        assertEquals("Hotkey: Cmd+Space (click to change, right click to clear)", label.getToolTipText());
    }
}
