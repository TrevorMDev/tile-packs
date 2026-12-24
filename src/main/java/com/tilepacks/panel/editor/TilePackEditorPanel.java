package com.tilepacks.panel.editor;

import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.data.TilePack;
import com.tilepacks.panel.TilePacksContainerPanel;
import com.tilepacks.panel.editor.actions.BackLabel;
import com.tilepacks.panel.editor.actions.BorderOpacityControl;
import com.tilepacks.panel.editor.actions.BorderOpacityModeBox;
import com.tilepacks.panel.editor.actions.BorderWidthControl;
import com.tilepacks.panel.editor.actions.DefaultColorButton;
import com.tilepacks.panel.editor.actions.DrawOnMinimapCheckBox;
import com.tilepacks.panel.editor.actions.FillOpacityControl;
import com.tilepacks.panel.editor.actions.ShowLabelsCheckBox;
import com.tilepacks.panel.editor.actions.TitleField;
import com.tilepacks.panel.editor.actions.UseForAllCheckBox;
import lombok.Getter;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Objects;

/** Contains all editor functions for a single pack. */
public class TilePackEditorPanel extends PluginPanel {
    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final TilePacksConfig config;

    private final PendingSaves saves;

    private final TitleField titleField;
    private final DefaultColorButton defaultColorButton;
    private final UseForAllCheckBox useForAllBox;
    private final FillOpacityControl fillOpacityControl;
    private final BorderWidthControl borderWidthControl;
    private final BorderOpacityModeBox borderOpacityModeBox;
    private final BorderOpacityControl borderOpacityControl;
    private final ShowLabelsCheckBox showLabelsBox;
    private final DrawOnMinimapCheckBox drawOnMinimapBox;

    @Getter
    private Integer packId;

    public TilePackEditorPanel(TilePackManager tilePackManager, PointManager pointManager,
                               ColorPickerManager colorPickerManager, TilePacksConfig config,
                               TilePacksContainerPanel rootPanel) {
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.config = config;
        setLayout(new BorderLayout());

        saves = new PendingSaves(() -> editablePackId() != null, pointManager::loadPoints);

        titleField = new TitleField(title -> saves.saveLater("title",
                () -> tilePackManager.updatePackTitle(packId, title)));
        defaultColorButton = new DefaultColorButton(colorPickerManager, this,
                this::editablePackId, this::saveDefaultColor);
        useForAllBox = new UseForAllCheckBox(selected -> saves.saveNow("useForAll",
                () -> tilePackManager.updatePackOverrideColorActive(packId, selected)));
        fillOpacityControl = new FillOpacityControl((value, debounce) -> save("fillOpacity", debounce,
                () -> tilePackManager.updatePackFillOpacity(packId, value.intValue())));
        borderWidthControl = new BorderWidthControl((value, debounce) -> save("borderWidth", debounce,
                () -> tilePackManager.updatePackBorderWidth(packId, value.doubleValue())));
        borderOpacityModeBox = new BorderOpacityModeBox(mode -> saves.saveNow("borderOpacityMode",
                () -> tilePackManager.updatePackOverrideOpacityMode(packId, mode)));
        borderOpacityControl = new BorderOpacityControl((value, debounce) -> save("borderOpacity", debounce,
                () -> tilePackManager.updatePackOverrideOpacity(packId, value.intValue())));
        showLabelsBox = new ShowLabelsCheckBox(selected -> saves.saveNow("showLabels",
                () -> tilePackManager.updatePackShowLabels(packId, selected)));
        drawOnMinimapBox = new DrawOnMinimapCheckBox(selected -> saves.saveNow("drawOnMinimap",
                () -> tilePackManager.updatePackDrawTilesOnMinimap(packId, selected)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 0, 0));
        header.add(new BackLabel(() -> {
            flushPendingTitle();
            rootPanel.showList();
        }), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(12, 0, 8, 0));
        content.setBackground(ColorScheme.DARK_GRAY_COLOR);

        content.add(new EditorSection("Pack Name", TitleField.TOOLTIP, titleField));
        content.add(Box.createVerticalStrut(12));
        content.add(new EditorSection("Default Tile Color", DefaultColorButton.TOOLTIP, createColorRow()));
        content.add(Box.createVerticalStrut(12));
        content.add(new EditorSection("Fill Opacity", FillOpacityControl.TOOLTIP, fillOpacityControl));
        content.add(Box.createVerticalStrut(12));
        content.add(new EditorSection("Border Width", BorderWidthControl.TOOLTIP, borderWidthControl));
        content.add(Box.createVerticalStrut(12));
        content.add(new EditorSection("Border Opacity Mode", BorderOpacityModeBox.TOOLTIP, borderOpacityModeBox));
        content.add(Box.createVerticalStrut(12));
        content.add(new EditorSection("Border Opacity", BorderOpacityControl.TOOLTIP, borderOpacityControl));
        content.add(Box.createVerticalStrut(12));
        content.add(showLabelsBox);
        content.add(Box.createVerticalStrut(4));
        content.add(drawOnMinimapBox);
        return content;
    }

    /** The color button fills the row with the "Use for all" checkbox on the right. */
    private JPanel createColorRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.add(defaultColorButton, BorderLayout.CENTER);
        row.add(useForAllBox, BorderLayout.EAST);
        return row;
    }

    /**
     * Shows the pack. The pack comes from preparePackForEditing, so every setting is already saved on it.
     * The plugin config is only a fallback for a setting that is somehow missing.
     */
    public void setPack(TilePack pack) {
        flushPendingTitle();
        packId = pack.id;
        titleField.setTitle(pack.packName == null ? "" : pack.packName);
        defaultColorButton.setColor(Objects.requireNonNullElse(pack.defaultColor, config.overrideColor()));
        useForAllBox.setSelected(Objects.requireNonNullElse(pack.overrideColorActive, config.overrideColorActive()));
        fillOpacityControl.setValue(Objects.requireNonNullElse(pack.fillOpacity, config.fillOpacity()));
        borderWidthControl.setValue(Objects.requireNonNullElse(pack.borderWidth, config.borderWidth()));
        borderOpacityModeBox.setMode(
                Objects.requireNonNullElse(pack.overrideOpacityMode, config.overrideOpacityMode()));
        borderOpacityControl.setValue(
                Objects.requireNonNullElse(pack.overrideOpacity, config.overrideOpacity()));
        showLabelsBox.setSelected(Objects.requireNonNullElse(pack.showLabels, config.showLabels()));
        drawOnMinimapBox.setSelected(
                Objects.requireNonNullElse(pack.drawTilesOnMinimap, config.drawTilesOnMinimmap()));
    }

    public void clearPack() {
        cancelPendingTitle();
        packId = null;
    }

    /** Stops the debounce timers and immediately saves any outstanding title or setting edit. */
    public void flushPendingTitle() {
        saves.flush();
    }

    /** Cancels debounced edits that must not be written to a newly active profile. */
    public void cancelPendingTitle() {
        saves.cancel();
    }

    /** The open pack's id, or null when no pack is open or it no longer exists. */
    private Integer editablePackId() {
        return packId != null && tilePackManager.getTilePacks().containsKey(packId) ? packId : null;
    }

    private void save(String key, boolean debounce, Runnable save) {
        if (debounce) {
            saves.saveLater(key, save);
        } else {
            saves.saveNow(key, save);
        }
    }

    private void saveDefaultColor(Integer selectedPackId, Color color) {
        saves.saveNow("defaultColor", () -> {
            tilePackManager.updatePackDefaultColor(selectedPackId, color);
            defaultColorButton.setColor(color);
        });
    }
}
