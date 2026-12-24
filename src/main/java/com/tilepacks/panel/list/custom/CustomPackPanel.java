package com.tilepacks.panel.list.custom;

import com.google.gson.Gson;
import com.tilepacks.logic.PointManager;
import com.tilepacks.validation.TilePackImportValidator;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.data.GroundMarkerPoint;
import com.tilepacks.panel.list.TilePacksListPanel;
import com.tilepacks.panel.TilePacksContainerPanel;
import net.runelite.client.ui.PluginPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * UI that handles the addition of new tile packs. This is the popup interface.
 */
public class CustomPackPanel extends PluginPanel {

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final Gson gson;
    private final TilePacksContainerPanel rootPanel;
    private final TilePacksListPanel tilePacksList;

    private final JButton importPackButton;
    private final JButton createEmptyPackButton;
    private final JPanel discordRow;
    private final JLabel discordShare;
    private final JLabel discordShareButton;

    private JDialog activeDialog;

    public CustomPackPanel(TilePackManager tilePackManager, PointManager pointManager,
                           Gson gson, TilePacksContainerPanel rootPanel, TilePacksListPanel tilePacksList) {
        super();
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.gson = gson;
        this.rootPanel = rootPanel;
        this.tilePacksList = tilePacksList;

        importPackButton = new JButton("Import Pack with Tiles");
        importPackButton.setHorizontalAlignment(JLabel.CENTER);
        importPackButton.setFocusable(false);
        importPackButton.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 10, 30));
        importPackButton.addActionListener(e -> showPackDialog(true));
        add(importPackButton);

        createEmptyPackButton = new JButton("Create Empty Pack");
        createEmptyPackButton.setHorizontalAlignment(JLabel.CENTER);
        createEmptyPackButton.setFocusable(false);
        createEmptyPackButton.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 10, 30));
        createEmptyPackButton.addActionListener(e -> showPackDialog(false));
        add(createEmptyPackButton);

        discordRow = new JPanel();
        discordRow.setLayout(new BorderLayout());
        discordRow.setBorder(new EmptyBorder(6, 4, 1, 4));
        add(discordRow, BorderLayout.SOUTH);

        discordShare = new JLabel("Got cool tiles? Share in discord!");
        discordRow.add(discordShare, BorderLayout.WEST);

        discordShareButton = new DiscordLinkLabel();
        discordRow.add(discordShareButton, BorderLayout.EAST);
    }

    /**
     * Shows a dialog asking for a pack name (and tiles, when importing).
     * Validation happens when submitting. Errors are shown inline and the dialog stays open.
     */
    private void showPackDialog(boolean withTiles) {
        // Already open: just bring it forward instead of stacking another one
        if (activeDialog != null && activeDialog.isDisplayable()) {
            activeDialog.toFront();
            activeDialog.requestFocus();
            return;
        }

        final Window owner = SwingUtilities.getWindowAncestor(this);
        final JDialog dialog = new JDialog(owner, withTiles ? "Import Pack" : "Create Empty Pack",
                Dialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        activeDialog = dialog;

        final JTextField nameField = new JTextField(24);
        final JTextArea tilesArea = new JTextArea(4, 24);
        tilesArea.setLineWrap(true);
        final JCheckBox editModeBox = new JCheckBox("Enter edit mode?");
        final JLabel errorLabel = new JLabel(" "); // blank but reserves the row so the layout doesn't jump
        errorLabel.setForeground(Color.RED);

        final JButton okButton = new JButton("OK");
        final JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            final String name = nameField.getText().trim();
            final String tiles = tilesArea.getText().trim();

            final String error = validate(name, tiles, withTiles);
            if (error != null) {
                errorLabel.setText(error);
                return;
            }

            dialog.dispose();
            createPack(name, withTiles ? tiles : "[]", editModeBox.isSelected());
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        // Layout
        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(10, 10, 4, 10));

        final JLabel nameLabel = new JLabel("Pack Name");
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(nameLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(nameField);

        if (withTiles) {
            final JLabel tilesLabel = new JLabel("Pack Tiles");
            tilesLabel.setAlignmentX(LEFT_ALIGNMENT);
            final JScrollPane tilesScroll = new JScrollPane(tilesArea);
            tilesScroll.setAlignmentX(LEFT_ALIGNMENT);
            form.add(Box.createVerticalStrut(10));
            form.add(tilesLabel);
            form.add(Box.createVerticalStrut(4));
            form.add(tilesScroll);
        }

        editModeBox.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(10));
        form.add(editModeBox);

        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(6));
        form.add(errorLabel);

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);

        // Enter = OK (except inside the tiles box, where it types a newline), Escape = Cancel
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                nameField.requestFocusInWindow();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (activeDialog == dialog) {
                    activeDialog = null;
                }
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /** Returns an error message, or null if the input is valid. */
    private String validate(String name, String tiles, boolean withTiles) {
        if (name.isEmpty()) {
            return "Must add a pack name";
        }
        if (withTiles) {
            if (tiles.isEmpty()) {
                return "Must add tiles";
            }
            if (!areTilesValid(tiles)) {
                return "Error parsing tiles, check the formatting";
            }
        }
        return null;
    }

    private void createPack(String name, String tilesJson, boolean enterEditMode) {
        final Integer packId = tilePackManager.addCustomPack(name, tilesJson);
        pointManager.loadPoints();
        tilePacksList.createTilePackPanels();

        // Switch to the editor last, once the pack exists and the list has been rebuilt
        if (enterEditMode && packId != null) {
            rootPanel.editPack(packId);
        }
    }

    private boolean areTilesValid(String tilesJson) {
        final List<GroundMarkerPoint> importPoints = tilePackManager.parseTiles(tilesJson);

        return importPoints != null
                && !importPoints.isEmpty()
                && TilePackImportValidator.isValid(tilesJson, gson);
    }
}