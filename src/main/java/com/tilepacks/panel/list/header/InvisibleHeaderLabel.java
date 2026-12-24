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
public class InvisibleHeaderLabel extends JLabel {
    private static final ImageIcon INVISIBLE_ICON_ACTIVE;
    private static final ImageIcon INVISIBLE_ICON_ACTIVE_HOVER;
    private static final ImageIcon INVISIBLE_ICON;
    private static final ImageIcon INVISIBLE_ICON_HOVER;

    private final FilterManager filterManager;
    private final TilePacksListPanel tilePacksList;

    static {
        // Icon is https://www.flaticon.com/free-icon/visible_4175339
        // Made by https://www.flaticon.com/authors/uicon
        final BufferedImage invisibleIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "invisible_icon.png");
        INVISIBLE_ICON_ACTIVE = new ImageIcon(ImageUtil.recolorImage(invisibleIcon, Color.white));
        INVISIBLE_ICON_ACTIVE_HOVER = new ImageIcon(ImageUtil.recolorImage(invisibleIcon, ColorUtil.colorWithAlpha(Color.white, 128)));
        INVISIBLE_ICON = new ImageIcon(invisibleIcon);
        INVISIBLE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(invisibleIcon, 0.50f));
    }

    InvisibleHeaderLabel(FilterManager filterManager, TilePacksListPanel tilePacksList) {
        super();
        this.filterManager = filterManager;
        this.tilePacksList = tilePacksList;

        if(filterManager.getShowInvisible()) {
            setIcon(INVISIBLE_ICON_ACTIVE);
        } else {
            setIcon(INVISIBLE_ICON);
        }
        setToolTipText("Show invisible packs");

        this.addMouseListener(new InvisibleHeaderLabelMouseAdapter());
    }

    class InvisibleHeaderLabelMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                if(filterManager.getShowInvisible()) {
                    filterManager.setShowInvisible(false);
                    setIcon(INVISIBLE_ICON_HOVER);
                } else {
                    filterManager.setShowInvisible(true);
                    setIcon(INVISIBLE_ICON_ACTIVE_HOVER);
                }
                tilePacksList.createTilePackPanels();
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if(filterManager.getShowInvisible()) {
                setIcon(INVISIBLE_ICON_ACTIVE_HOVER);
            } else {
                setIcon(INVISIBLE_ICON_HOVER);
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if(filterManager.getShowInvisible()) {
                setIcon(INVISIBLE_ICON_ACTIVE);
            } else {
                setIcon(INVISIBLE_ICON);
            }
        }
    }
}

