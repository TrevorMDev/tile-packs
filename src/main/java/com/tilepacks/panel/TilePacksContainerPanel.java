package com.tilepacks.panel;

import com.google.gson.Gson;
import com.tilepacks.logic.FilterManager;
import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackEditingManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.data.TilePack;
import com.tilepacks.panel.editor.TilePackEditorPanel;
import com.tilepacks.panel.list.TilePacksListPanel;
import net.runelite.api.Client;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.PluginPanel;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

/** Root navigation panel for the pack list and the pack editor. */
public class TilePacksContainerPanel extends PluginPanel {
    private final TilePackManager tilePackManager;
    private final TilePackEditingManager tilePackEditingManager;
    private final TilePacksListPanel listPanel;
    private final TilePackEditorPanel editorPanel;
    private JPanel activePanel;

    public TilePacksContainerPanel(TilePackManager tilePackManager,
                                   TilePackEditingManager tilePackEditingManager,
                                   PointManager pointManager,
                                   FilterManager filterManager,
                                   ChatMessageManager chatMessageManager,
                                   Gson gson,
                                   Client client,
                                   ColorPickerManager colorPickerManager,
                                   TilePacksConfig config) {
        this.tilePackManager = tilePackManager;
        this.tilePackEditingManager = tilePackEditingManager;
        setLayout(new BorderLayout());

        listPanel = new TilePacksListPanel(tilePackManager, pointManager, filterManager,
                chatMessageManager, gson, this);
        editorPanel = new TilePackEditorPanel(tilePackManager, pointManager, colorPickerManager, config, this);

        showPanel(listPanel);
    }

    /** Prepares the manager-owned record before displaying it for editing. */
    public void editPack(Integer packId) {
        flushPendingTitle();
        TilePack pack = tilePackEditingManager.openPack(packId);
        if (pack == null) {
            return;
        }

        editorPanel.setPack(pack);
        showPanel(editorPanel);
    }

    public void showList() {
        tilePackEditingManager.stopEditing();
        flushPendingTitle();
        editorPanel.clearPack();
        listPanel.createTilePackPanels();
        showPanel(listPanel);
    }

    private void showPanel(JPanel panel) {
        if (activePanel == panel) {
            return;
        }
        removeAll();
        activePanel = panel;
        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /** Stops the debounce timer and immediately saves any outstanding title edit. */
    public void flushPendingTitle() {
        if (editorPanel != null) {
            editorPanel.flushPendingTitle();
        }
    }

    /** Discards a pending title edit when the active RuneLite profile changes. */
    public void cancelPendingTitleEdit() {
        tilePackEditingManager.stopEditing();
        cancelPendingTitle();

        Runnable showList = () -> {
            listPanel.createTilePackPanels();
            showPanel(listPanel);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            showList.run();
        } else {
            SwingUtilities.invokeLater(showList);
        }
    }

    /** Discards a pending title edit without changing the current view. */
    public void cancelPendingTitle() {
        tilePackEditingManager.stopEditing();
        if (editorPanel != null) {
            editorPanel.clearPack();
        }
    }

    /** Rebuilds the pack list, e.g. after a hotkey toggled a pack. Safe from any thread. */
    public void refreshList() {
        SwingUtilities.invokeLater(listPanel::createTilePackPanels);
    }

    @Override
    public void removeNotify() {
        cancelPendingTitle();
        super.removeNotify();
    }
}