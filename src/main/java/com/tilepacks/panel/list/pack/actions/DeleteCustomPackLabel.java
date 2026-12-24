package com.tilepacks.panel.list.pack.actions;

import com.tilepacks.logic.PointManager;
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
 * UI control that handles the deletion of custom packs
 */
public class DeleteCustomPackLabel extends JLabel {
    private static final ImageIcon DELETE_ICON;
    private static final ImageIcon DELETE_ICON_HOVER;

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final TilePack tilePack;
    private final TilePacksListPanel tilePacksList;

    static {
        // Icon is https://www.flaticon.com/free-icon/close_1828665
        // Made by https://www.flaticon.com/authors/pixel-perfect
        final BufferedImage deleteIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "delete_icon.png");
        DELETE_ICON = new ImageIcon(deleteIcon);
        DELETE_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(deleteIcon, 0.50f));
    }

    public DeleteCustomPackLabel(TilePackManager tilePackManager, PointManager pointManager, TilePack tilePack, TilePacksListPanel tilePacksList) {
        super();
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.tilePack = tilePack;
        this.tilePacksList = tilePacksList;

        setIcon(DELETE_ICON);
        setToolTipText("Delete this custom pack, this is permanent");
        addMouseListener(new DeleteCustomPackMouseAdapter(this));
    }

    class DeleteCustomPackMouseAdapter extends MouseAdapter {
        private final DeleteCustomPackLabel deleteCustomPackLabel;

        DeleteCustomPackMouseAdapter(DeleteCustomPackLabel deleteCustomPackLabel) {
            this.deleteCustomPackLabel = deleteCustomPackLabel;
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                final int result = JOptionPane.showOptionDialog(deleteCustomPackLabel,
                        "Are you sure you want to delete this pack?",
                        "Delete Pack?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                        null, new String[]{"Yes", "No"}, "No");

                if (result == JOptionPane.YES_OPTION) {
                    tilePackManager.removeCustomPack(tilePack.id);
                    pointManager.loadPoints();
                    tilePacksList.createTilePackPanels();
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            setIcon(DELETE_ICON_HOVER);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            setIcon(DELETE_ICON);
        }
    }
}

