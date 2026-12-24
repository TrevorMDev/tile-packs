package com.tilepacks.panel.list.header;

import com.tilepacks.logic.FilterManager;
import com.tilepacks.TilePacksPlugin;
import com.tilepacks.panel.list.TilePacksListPanel;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * UI control that handles the filtering of the list as visible, invisible or both.
 */
public class VisibleHeaderLabel extends JLabel {
    private static final ImageIcon VISIBLE_ICON_ACTIVE;
    private static final ImageIcon VISIBLE_ICON_ACTIVE_HOVER;
    private static final ImageIcon VISIBLE_ICON;
    private static final ImageIcon VISIBLE_ICON_HOVER;

    private final FilterManager filterManager;
    private final TilePacksListPanel tilePacksList;

    static {
        // Icon is https://www.flaticon.com/free-icon/visibility_3395544
        // Made by https://www.flaticon.com/authors/andrean-prabowo
        final BufferedImage visibleIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "visible_icon.png");
        VISIBLE_ICON_ACTIVE = new ImageIcon(ImageUtil.recolorImage(visibleIcon, Color.white));
        VISIBLE_ICON_ACTIVE_HOVER = new ImageIcon(ImageUtil.recolorImage(visibleIcon, ColorUtil.colorWithAlpha(Color.white, 128)));
        VISIBLE_ICON = new ImageIcon(visibleIcon);
        VISIBLE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(visibleIcon, 0.50f));
    }

    VisibleHeaderLabel(FilterManager filterManager, TilePacksListPanel tilePacksList) {
        super();
        this.filterManager = filterManager;
        this.tilePacksList = tilePacksList;

        if(filterManager.getShowVisible()) {
            setIcon(VISIBLE_ICON_ACTIVE);
        } else {
            setIcon(VISIBLE_ICON);
        }
        setToolTipText("Show visible tile packs");

        this.addMouseListener(new VisibleHeaderLabelMouseAdapter());
    }

    class VisibleHeaderLabelMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                if(filterManager.getShowVisible()) {
                    filterManager.setShowVisible(false);
                    setIcon(VISIBLE_ICON_HOVER);
                } else {
                    filterManager.setShowVisible(true);
                    setIcon(VISIBLE_ICON_ACTIVE_HOVER);
                }
                tilePacksList.createTilePackPanels();
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if(filterManager.getShowVisible()) {
                setIcon(VISIBLE_ICON_ACTIVE_HOVER);
            } else {
                setIcon(VISIBLE_ICON_HOVER);
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if(filterManager.getShowVisible()) {
                setIcon(VISIBLE_ICON_ACTIVE);
            } else {
                setIcon(VISIBLE_ICON);
            }
        }
    }
}

