package com.tilepacks.panel.list.header;

import com.tilepacks.logic.FilterManager;
import com.tilepacks.panel.list.TilePacksListPanel;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * The header that lives at the top of the panel above the list of tile packs
 * Handles the search bar and global filters
 */
public class HeaderPanel extends JPanel {
    private final FilterManager filterManager;
    private final TilePacksListPanel tilePacksList;

    private final IconTextField searchTextField;
    private final JPanel bottomPanel = new JPanel();
    private final JPanel filterPanel = new JPanel();
    private final VisibleHeaderLabel visibleListLabel;
    private final InvisibleHeaderLabel invisibleListLabel;
    private final GithubLinkLabel githubLinkLabel;

    public HeaderPanel(FilterManager filterManager, TilePacksListPanel tilePacksList) {
        super();
        this.filterManager = filterManager;
        this.tilePacksList = tilePacksList;

        setLayout(new BorderLayout());

        searchTextField = new IconTextField();
        searchTextField.setIcon(IconTextField.Icon.SEARCH);
        searchTextField.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 20, 30));
        searchTextField.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        searchTextField.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
        searchTextField.setMinimumSize(new Dimension(0, 30));
        searchTextField.addKeyListener(new SearchTextFieldKeyListener());
        searchTextField.addClearListener(tilePacksList::createTilePackPanels);
        add(searchTextField, BorderLayout.CENTER);

        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        bottomPanel.setBorder(new MatteBorder(1, 0, 0, 0, ColorScheme.DARK_GRAY_COLOR));
        add(bottomPanel, BorderLayout.SOUTH);

        filterPanel.setLayout(new FlowLayout(FlowLayout.LEADING, 4, 6));
        filterPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        bottomPanel.add(filterPanel, BorderLayout.WEST);

        visibleListLabel = new VisibleHeaderLabel(filterManager, tilePacksList);
        filterPanel.add(visibleListLabel);
        invisibleListLabel = new InvisibleHeaderLabel(filterManager, tilePacksList);
        filterPanel.add(invisibleListLabel);

        githubLinkLabel = new GithubLinkLabel();
        githubLinkLabel.setBorder(new EmptyBorder(0, 0, 0, 8));
        bottomPanel.add(githubLinkLabel, BorderLayout.EAST);
    }

    public String getSearchText() {
        return searchTextField.getText();
    }

    class SearchTextFieldKeyListener implements KeyListener {
        @Override
        public void keyTyped(KeyEvent e) {
        }

        @Override
        public void keyPressed(KeyEvent e) {
        }

        @Override
        public void keyReleased(KeyEvent e) {
            tilePacksList.createTilePackPanels();
        }
    }
}

