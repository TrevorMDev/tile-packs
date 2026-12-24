package com.tilepacks.panel.list;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.tilepacks.logic.FilterManager;
import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.data.TilePack;
import com.tilepacks.panel.TilePacksContainerPanel;
import com.tilepacks.panel.list.custom.CustomPackPanel;
import com.tilepacks.panel.list.header.HeaderPanel;
import com.tilepacks.panel.list.pack.TilePackPanel;
import net.runelite.client.chat.ChatMessageManager;

import javax.swing.*;
import java.awt.*;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * UI panel parent, contains all content for the panel.
 */
public class TilePacksListPanel extends JPanel {

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final FilterManager filterManager;
    private final ChatMessageManager chatMessageManager;
    private final Gson gson;
    private final TilePacksContainerPanel rootPanel;

    private final HeaderPanel headerPanel;
    private final JPanel listContainer = new JPanel();

    public TilePacksListPanel(TilePackManager tilePackManager,
                              PointManager pointManager,
                              FilterManager filterManager,
                              ChatMessageManager chatMessageManager,
                              Gson gson,
                              TilePacksContainerPanel rootPanel
    ) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.filterManager = filterManager;
        this.chatMessageManager = chatMessageManager;
        this.gson = gson;
        this.rootPanel = rootPanel;

        headerPanel = new HeaderPanel(filterManager, this);
        add(headerPanel);

        add(listContainer);
        listContainer.setLayout(new GridLayout(0, 1, 0, 0));

        CustomPackPanel customPackManager = new CustomPackPanel(tilePackManager, pointManager, gson, rootPanel, this);

        add(customPackManager);

        createTilePackPanels();
    }

    public void createTilePackPanels() {
        listContainer.removeAll();
        String search = headerPanel.getSearchText();
        for (Map.Entry<Integer, TilePack> pack : tilePackManager.getTilePacks().entrySet().stream()
            .sorted(Comparator.comparing(entry -> entry.getValue().packName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList())) {
            TilePack tilePack = pack.getValue();
            boolean matchesSearch = Strings.isNullOrEmpty(search) || tilePack.packName.toLowerCase().contains(search.toLowerCase());
            boolean matchesFilters = (filterManager.getShowVisible() && tilePack.visible) || (filterManager.getShowInvisible() && !tilePack.visible);

            if (matchesSearch && matchesFilters) {
                JPanel tile = new TilePackPanel(tilePackManager, pointManager, chatMessageManager,
                    gson, this, rootPanel, tilePack);
                listContainer.add(tile);
            }
        }
        listContainer.revalidate();
        listContainer.repaint();
    }
}