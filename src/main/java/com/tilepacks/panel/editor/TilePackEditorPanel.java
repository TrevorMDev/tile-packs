package com.tilepacks.panel.editor;

import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.data.TilePack;
import com.tilepacks.panel.TilePacksContainerPanel;
import com.tilepacks.panel.editor.actions.BackLabel;
import com.tilepacks.panel.editor.actions.BorderOpacityControl;
import com.tilepacks.panel.editor.actions.BorderOpacityModeButtons;
import com.tilepacks.panel.editor.actions.BorderWidthControl;
import com.tilepacks.panel.editor.actions.DefaultColorButton;
import com.tilepacks.panel.editor.actions.DrawOnMinimapCheckBox;
import com.tilepacks.panel.editor.actions.FillOpacityControl;
import com.tilepacks.panel.editor.actions.ShowLabelsCheckBox;
import com.tilepacks.panel.editor.actions.TitleField;
import com.tilepacks.panel.editor.actions.UseForAllCheckBox;
import lombok.Getter;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Objects;

/**
 * Contains all editor functions for a single pack.
 * <p>
 * More settings are expected here, so there is no exit button at the bottom that could be pushed out of view.
 * Related controls are grouped into {@link EditorSection} boxes, one setting per row, all left aligned.
 */
public class TilePackEditorPanel extends PluginPanel {
    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final TilePacksConfig config;

    private final PendingSaves saves;

    private final EditTipPanel editTip;
    private final TitleField titleField;
    private final DefaultColorButton defaultColorButton;
    private final UseForAllCheckBox useForAllBox;
    private final FillOpacityControl fillOpacityControl;
    private final BorderWidthControl borderWidthControl;
    private final BorderOpacityModeButtons borderOpacityModeButtons;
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

        editTip = new EditTipPanel(tilePackManager::dismissEditTip);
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
        borderOpacityControl = new BorderOpacityControl((value, debounce) -> save("borderOpacity", debounce,
                () -> tilePackManager.updatePackOverrideOpacity(packId, value.intValue())));
        borderOpacityModeButtons = new BorderOpacityModeButtons(mode -> {
            enableBorderOpacity(mode);
            saves.saveNow("borderOpacityMode",
                    () -> tilePackManager.updatePackOverrideOpacityMode(packId, mode));
        });
        fillOpacityControl.setLabel("Opacity");
        borderWidthControl.setLabel("Width");
        borderOpacityControl.setLabel("Opacity");
        showLabelsBox = new ShowLabelsCheckBox(selected -> saves.saveNow("showLabels",
                () -> tilePackManager.updatePackShowLabels(packId, selected)));
        drawOnMinimapBox = new DrawOnMinimapCheckBox(selected -> saves.saveNow("drawOnMinimap",
                () -> tilePackManager.updatePackDrawTilesOnMinimap(packId, selected)));

        add(new BackLabel(() -> {
            flushPendingTitle();
            rootPanel.showList();
        }), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(8, 0, 8, 0));
        content.setBackground(ColorScheme.DARK_GRAY_COLOR);

        content.add(editTip);
        content.add(new EditorSection("Pack Name", TitleField.TOOLTIP, titleField));
        content.add(Box.createVerticalStrut(8));
        content.add(new EditorSection("Default Tile Color", DefaultColorButton.TOOLTIP,
                defaultColorButton, useForAllBox));
        content.add(Box.createVerticalStrut(8));
        content.add(new EditorSection("Fill", FillOpacityControl.TOOLTIP, fillOpacityControl));
        content.add(Box.createVerticalStrut(8));
        content.add(new EditorSection("Border", null,
                borderWidthControl, createModeLabel(), borderOpacityModeButtons, borderOpacityControl));
        content.add(Box.createVerticalStrut(8));
        content.add(new EditorSection("Display", null, showLabelsBox, drawOnMinimapBox));
        return content;
    }

    private JLabel createModeLabel() {
        JLabel label = new JLabel("Opacity Mode");
        label.setFont(FontManager.getRunescapeFont());
        label.setToolTipText(BorderOpacityModeButtons.TOOLTIP);
        return label;
    }

    /**
     * Shows the pack. The pack comes from preparePackForEditing, so every setting is already saved on it.
     * The plugin config is only a fallback for a setting that is somehow missing.
     */
    public void setPack(TilePack pack) {
        flushPendingTitle();
        packId = pack.id;
        editTip.setVisible(!tilePackManager.isEditTipDismissed());
        titleField.setTitle(pack.packName == null ? "" : pack.packName);
        defaultColorButton.setColor(Objects.requireNonNullElse(pack.defaultColor, config.overrideColor()));
        useForAllBox.setSelected(Objects.requireNonNullElse(pack.overrideColorActive, config.overrideColorActive()));
        fillOpacityControl.setValue(Objects.requireNonNullElse(pack.fillOpacity, config.fillOpacity()));
        borderWidthControl.setValue(Objects.requireNonNullElse(pack.borderWidth, config.borderWidth()));
        OverrideOpacityMode mode =
                Objects.requireNonNullElse(pack.overrideOpacityMode, config.overrideOpacityMode());
        borderOpacityModeButtons.setMode(mode);
        enableBorderOpacity(mode);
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

    /** Border opacity has no effect while the mode is off. It is greyed out, not hidden, so nothing jumps. */
    private void enableBorderOpacity(OverrideOpacityMode mode) {
        borderOpacityControl.setEnabled(mode != OverrideOpacityMode.OFF);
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
