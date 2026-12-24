package com.tilepacks.panel.list.header;

import com.tilepacks.TilePacksPlugin;
import com.tilepacks.data.TilePack;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * UI control that navigates to GitHub
 */
public class GithubLinkLabel extends JLabel {
    private static final ImageIcon HELP_ICON;
    private static final ImageIcon HELP_ICON_HOVER;
    private static final String GITHUB_LINK = "https://github.com/TrevorMDev/tile-packs?tab=readme-ov-file#tile-packs";

    static {
        // Icon is https://www.flaticon.com/free-icon/help-web-button_18436
        // Made by https://www.flaticon.com/authors/freepik
        final BufferedImage helpIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "question_mark_icon.png");
        HELP_ICON = new ImageIcon(helpIcon);
        HELP_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(helpIcon, 0.50f));
    }

    GithubLinkLabel() {
        super();

        setIcon(HELP_ICON);
        setToolTipText("Click for help with Tile Packs");
        addMouseListener(new HelpLinkMouseAdapter());
    }

    class HelpLinkMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                LinkBrowser.browse(GITHUB_LINK);
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            setIcon(HELP_ICON_HOVER);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            setIcon(HELP_ICON);
        }
    }
}

