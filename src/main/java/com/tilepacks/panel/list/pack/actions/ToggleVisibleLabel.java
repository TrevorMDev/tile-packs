package com.tilepacks.panel.list.pack.actions;

import com.tilepacks.logic.TilePackManager;
import com.tilepacks.TilePacksPlugin;
import com.tilepacks.data.TilePack;
import com.tilepacks.panel.list.TilePacksListPanel;
import net.runelite.client.util.ImageUtil;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * UI control that handles the toggling of if a pack is visible or hidden
 */
public class ToggleVisibleLabel extends JLabel {
    private static final ImageIcon VISIBLE_ICON;
    private static final ImageIcon VISIBLE_ICON_HOVER;
    private static final ImageIcon INVISIBLE_ICON;
    private static final ImageIcon INVISIBLE_ICON_HOVER;

    private final TilePackManager tilePackManager;

    private final TilePack tilePack;
    private final TilePacksListPanel tilePacksList;

    static {
        // Icon is https://www.flaticon.com/free-icon/visibility_3395544
        // Made by https://www.flaticon.com/authors/andrean-prabowo
        final BufferedImage visibleIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "visible_icon.png");
        VISIBLE_ICON = new ImageIcon(visibleIcon);
        VISIBLE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(visibleIcon, 0.50f));

        // Icon is https://www.flaticon.com/free-icon/visible_4175339
        // Made by https://www.flaticon.com/authors/uicon
        final BufferedImage invisibleIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "invisible_icon.png");
        INVISIBLE_ICON = new ImageIcon(invisibleIcon);
        INVISIBLE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(invisibleIcon, 0.50f));
    }

    public ToggleVisibleLabel(TilePackManager tilePackManager,
                              TilePack tilePack,
                              TilePacksListPanel tilePacksList) {
        super();
        this.tilePackManager = tilePackManager;
        this.tilePack = tilePack;
        this.tilePacksList = tilePacksList;

        if (tilePack.visible) {
            setIcon(VISIBLE_ICON);
            setToolTipText("Hide pack from list without deleting");
        } else {
            setIcon(INVISIBLE_ICON);
            setToolTipText("Show tile pack in main list");
        }

        this.addMouseListener(new ToggleVisibleMouseAdapter());
    }

    class ToggleVisibleMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                tilePack.visible = !tilePack.visible;
                if (tilePack.visible) {
                    setIcon(VISIBLE_ICON);
                    setToolTipText("Hide pack from list without deleting");
                } else {
                    setIcon(INVISIBLE_ICON);
                    setToolTipText("Show tile pack in main list");
                }
                tilePackManager.updatePack(tilePack);
                tilePacksList.createTilePackPanels();
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if (tilePack.visible) {
                setIcon(VISIBLE_ICON_HOVER);
            } else {
                setIcon(INVISIBLE_ICON_HOVER);
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (tilePack.visible) {
                setIcon(VISIBLE_ICON);
            } else {
                setIcon(INVISIBLE_ICON);
            }
        }
    }
}

