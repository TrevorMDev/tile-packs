package com.tilepacks.panel.list.pack.actions;

import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.TilePacksPlugin;
import com.tilepacks.data.TilePack;
import net.runelite.client.util.ImageUtil;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * UI control that handles the enabling and disabling of the TilePack
 */
public class TogglePackLabel extends JLabel {
    private static final ImageIcon ADD_ICON;
    private static final ImageIcon ADD_ICON_HOVER;
    private static final ImageIcon REMOVE_ICON;
    private static final ImageIcon REMOVE_ICON_HOVER;

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final TilePack tilePack;
    private final Runnable onToggle;

    static {
        // Icon is https://www.flaticon.com/free-icon/plus_1828819
        // Made by https://www.flaticon.com/authors/pixel-perfect
        final BufferedImage addIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "add_icon.png");
        ADD_ICON = new ImageIcon(addIcon);
        ADD_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(addIcon, 0.53f));
        // Icon is https://www.flaticon.com/free-icon/minus_11433623
        // Made by https://www.flaticon.com/authors/utari-nuraeni
        final BufferedImage removeIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "remove_icon.png");
        REMOVE_ICON = new ImageIcon(removeIcon);
        REMOVE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(removeIcon, 0.50f));
    }

    public TogglePackLabel(TilePackManager tilePackManager, PointManager pointManager, TilePack tilePack,
                           Runnable onToggle) {
        super();
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.tilePack = tilePack;
        this.onToggle = onToggle;

        if(tilePackManager.isPackEnabled(tilePack.id)) {
            setIcon(REMOVE_ICON);
            setToolTipText("Remove tiles");
        } else {
            setIcon(ADD_ICON);
            setToolTipText("Add tiles");
        }
        addMouseListener(new HelpLinkMouseAdapter());
    }

    class HelpLinkMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                if(tilePackManager.isPackEnabled(tilePack.id)) {
                    //remove click
                    tilePackManager.removeEnabledPack(tilePack.id);
                    setIcon(ADD_ICON_HOVER);
                    setToolTipText("Add tiles");
                } else {
                    //add click
                    tilePackManager.addEnabledPack(tilePack.id);
                    setIcon(REMOVE_ICON_HOVER);
                    setToolTipText("Remove tiles");
                }
                pointManager.loadPoints();
                onToggle.run();
                revalidate();
                repaint();
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if(tilePackManager.isPackEnabled(tilePack.id)) {
                setIcon(REMOVE_ICON_HOVER);
            } else {
                setIcon(ADD_ICON_HOVER);
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if(tilePackManager.isPackEnabled(tilePack.id)) {
                setIcon(REMOVE_ICON);
            } else {
                setIcon(ADD_ICON);
            }
        }
    }
}

