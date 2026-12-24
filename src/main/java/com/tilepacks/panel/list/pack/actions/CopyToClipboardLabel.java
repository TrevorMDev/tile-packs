package com.tilepacks.panel.list.pack.actions;

import com.google.gson.Gson;
import com.tilepacks.TilePacksPlugin;
import com.tilepacks.data.TilePack;
import net.runelite.api.ChatMessageType;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.util.ImageUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * UI control that handles copying the tiles of a pack to the clipboard
 */
public class CopyToClipboardLabel extends JLabel {
    private static final ImageIcon COPY_ICON;
    private static final ImageIcon COPY_ICON_HOVER;

    private final ChatMessageManager chatMessageManager;
    private final Gson gson;
    private final TilePack tilePack;

    static {
        // Icon is https://www.flaticon.com/free-icon/close_1828665
        // Made by https://www.flaticon.com/authors/pixel-perfect
        final BufferedImage copyIcon = ImageUtil.loadImageResource(TilePacksPlugin.class, "copy_icon.png");
        COPY_ICON = new ImageIcon(copyIcon);
        COPY_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(copyIcon, 0.50f));
    }

    public CopyToClipboardLabel(ChatMessageManager chatMessageManager, Gson gson, TilePack tilePack) {
        super();
        this.chatMessageManager = chatMessageManager;
        this.gson = gson;
        this.tilePack = tilePack;

        setIcon(COPY_ICON);
        setToolTipText("Copy tiles of pack to clipboard");
        addMouseListener(new CopyToClipboardMouseAdapter());
    }

    class CopyToClipboardMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                final String copy = tilePack.packTiles;

                Toolkit.getDefaultToolkit()
                        .getSystemClipboard()
                        .setContents(new StringSelection(copy), null);
                chatMessageManager.queue(QueuedMessage.builder()
                        .type(ChatMessageType.CONSOLE)
                        .runeLiteFormattedMessage(tilePack.packName + " tiles copied to clipboard")
                        .build());
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            setIcon(COPY_ICON_HOVER);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            setIcon(COPY_ICON);
        }
    }
}

