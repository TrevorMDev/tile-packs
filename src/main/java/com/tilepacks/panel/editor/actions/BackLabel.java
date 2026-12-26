package com.tilepacks.panel.editor.actions;

import com.tilepacks.TilePacksPlugin;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.ImageUtil;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * UI control that returns from the pack editor to the list.
 * A full width row with text, to be an easy target. Kept apart from the pack name, which felt cramped beside it.
 */
public class BackLabel extends JLabel {
    private static final ImageIcon BACK_ICON =
            new ImageIcon(ImageUtil.loadImageResource(TilePacksPlugin.class, "back_icon.png"));

    public BackLabel(Runnable onBack) {
        super("Back to packs");
        setIcon(BACK_ICON);
        setIconTextGap(8);
        setFont(FontManager.getRunescapeFont());
        setOpaque(true);
        setBackground(ColorScheme.DARKER_GRAY_COLOR);
        setBorder(new EmptyBorder(6, 8, 6, 8));
        setToolTipText("Back to list view");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    onBack.run();
                }
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                setBackground(ColorScheme.DARKER_GRAY_COLOR);
            }
        });
    }
}
