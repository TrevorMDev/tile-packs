package com.tilepacks.ui.panel.editor;

import com.tilepacks.PointManager;
import com.tilepacks.TilePackManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.data.TilePack;
import com.tilepacks.ui.panel.TilePacksContainerPanel;
import com.tilepacks.ui.panel.editor.actions.BackLabel;
import com.tilepacks.ui.panel.editor.actions.PreviewButton;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/** Contains all editor functions for a single pack. */
public class TilePackEditorPanel extends PluginPanel {
    private static final int MAX_FILL_OPACITY = 255;
    // The border width slider counts half pixel steps, so 20 steps is 10 pixels
    private static final double BORDER_WIDTH_STEP = 0.5;
    private static final int MAX_BORDER_WIDTH_STEPS = 20;
    private static final double MAX_BORDER_WIDTH = MAX_BORDER_WIDTH_STEPS * BORDER_WIDTH_STEP;
    private static final int MAX_OVERRIDE_OPACITY = 100;
    private static final int SPINNER_COLUMNS = 4;

    private static final String TITLE_TOOLTIP =
            "The name shown for this pack in the pack list.";
    private static final String COLOR_TOOLTIP =
            "<html>Default color for this pack's tiles. Used for new tiles you<br>mark, and for any tile that has no color of its own.</html>";
    private static final String FILL_OPACITY_TOOLTIP =
            "<html>How opaque the tile fill is for this pack<br>(0 = invisible, 255 = solid). Follows the plugin's<br>Default Fill Opacity until you change it.</html>";
    private static final String BORDER_WIDTH_TOOLTIP =
            "<html>Width of the tile border in pixels for this pack.<br>Follows the plugin's Default Border Width<br>until you change it.</html>";
    private static final String OVERRIDE_OPACITY_MODE_TOOLTIP =
            "<html>Overrides the opacity of this pack's tile colors.<br>Off: tiles keep their own opacity.<br>All: every tile uses the Override Opacity.<br>Cap: opacity is lowered to the Override Opacity,<br>but never raised. Follows the plugin's Default<br>Override Opacity Mode until you change it.</html>";
    private static final String OVERRIDE_OPACITY_TOOLTIP =
            "<html>The opacity (0-100) used by the Override Opacity Mode<br>for this pack. Follows the plugin's Default Override<br>Opacity until you change it.</html>";

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final ColorPickerManager colorPickerManager;
    private final TilePacksConfig config;
    private final TilePacksContainerPanel rootPanel;
    private final JTextField titleField = new JTextField();
    private final PreviewButton defaultColorButton = new PreviewButton();
    private final JSlider fillOpacitySlider = new JSlider(0, MAX_FILL_OPACITY);
    private final JSpinner fillOpacitySpinner = createSpinner(
            new SpinnerNumberModel(0, 0, MAX_FILL_OPACITY, 1), "0");
    private final JSlider borderWidthSlider = new JSlider(0, MAX_BORDER_WIDTH_STEPS);
    private final JSpinner borderWidthSpinner = createSpinner(
            new SpinnerNumberModel(0.0, 0.0, MAX_BORDER_WIDTH, BORDER_WIDTH_STEP), "0.0#");
    private final JComboBox<OverrideOpacityMode> overrideOpacityModeBox =
            new JComboBox<>(OverrideOpacityMode.values());
    private final JSlider overrideOpacitySlider = new JSlider(0, MAX_OVERRIDE_OPACITY);
    private final JSpinner overrideOpacitySpinner = createSpinner(
            new SpinnerNumberModel(0, 0, MAX_OVERRIDE_OPACITY, 1), "0");
    private final Timer saveTimer;
    private final Timer settingsTimer;

    private Integer packId;
    private boolean updatingField;
    private volatile boolean titleSavePending;
    private boolean fillOpacitySavePending;
    private boolean borderWidthSavePending;
    private boolean overrideOpacityModeSavePending;
    private boolean overrideOpacitySavePending;

    public TilePackEditorPanel(TilePackManager tilePackManager, PointManager pointManager,
                               ColorPickerManager colorPickerManager, TilePacksConfig config,
                               TilePacksContainerPanel rootPanel) {
        this.tilePackManager = tilePackManager;
        this.pointManager = pointManager;
        this.colorPickerManager = colorPickerManager;
        this.config = config;
        this.rootPanel = rootPanel;
        setLayout(new BorderLayout());

        BackLabel backButton = new BackLabel(() -> {
            flushPendingTitle();
            rootPanel.showList();
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 0, 0));
        header.add(backButton, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(12, 0, 8, 0));
        content.setBackground(ColorScheme.DARK_GRAY_COLOR);

        JLabel titleLabel = new JLabel("Pack Name");
        titleLabel.setFont(FontManager.getRunescapeFont());
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        titleField.setColumns(24);
        Dimension titleFieldSize = new Dimension(Integer.MAX_VALUE, titleField.getPreferredSize().height + 4);
        titleField.setPreferredSize(new Dimension(titleField.getPreferredSize().width, titleFieldSize.height));
        titleField.setMaximumSize(titleFieldSize);
        titleField.setAlignmentX(LEFT_ALIGNMENT);
        setTooltip(TITLE_TOOLTIP, titleLabel, titleField);
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(titleField);
        JLabel colorLabel = new JLabel("Default Tile Color");
        colorLabel.setFont(FontManager.getRunescapeFont());
        colorLabel.setAlignmentX(LEFT_ALIGNMENT);
        defaultColorButton.setAlignmentX(LEFT_ALIGNMENT);
        setTooltip(COLOR_TOOLTIP, colorLabel, defaultColorButton);
        defaultColorButton.addActionListener(event -> openColorPicker());
        content.add(Box.createVerticalStrut(12));
        content.add(colorLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(defaultColorButton);

        JLabel fillOpacityLabel = new JLabel("Fill Opacity");
        fillOpacityLabel.setFont(FontManager.getRunescapeFont());
        fillOpacityLabel.setAlignmentX(LEFT_ALIGNMENT);
        fillOpacitySlider.setOpaque(false);
        setTooltip(FILL_OPACITY_TOOLTIP, fillOpacityLabel, fillOpacitySlider);
        setSpinnerTooltip(FILL_OPACITY_TOOLTIP, fillOpacitySpinner);
        fillOpacitySlider.addChangeListener(event -> fillOpacitySliderChanged());
        fillOpacitySpinner.addChangeListener(event -> fillOpacitySpinnerChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(fillOpacityLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(createSliderRow(fillOpacitySlider, fillOpacitySpinner));

        JLabel borderWidthLabel = new JLabel("Border Width");
        borderWidthLabel.setFont(FontManager.getRunescapeFont());
        borderWidthLabel.setAlignmentX(LEFT_ALIGNMENT);
        borderWidthSlider.setOpaque(false);
        setTooltip(BORDER_WIDTH_TOOLTIP, borderWidthLabel, borderWidthSlider);
        setSpinnerTooltip(BORDER_WIDTH_TOOLTIP, borderWidthSpinner);
        borderWidthSlider.addChangeListener(event -> borderWidthSliderChanged());
        borderWidthSpinner.addChangeListener(event -> borderWidthSpinnerChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(borderWidthLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(createSliderRow(borderWidthSlider, borderWidthSpinner));

        JLabel overrideOpacityModeLabel = new JLabel("Override Opacity Mode");
        overrideOpacityModeLabel.setFont(FontManager.getRunescapeFont());
        overrideOpacityModeLabel.setAlignmentX(LEFT_ALIGNMENT);
        overrideOpacityModeBox.setAlignmentX(LEFT_ALIGNMENT);
        overrideOpacityModeBox.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, overrideOpacityModeBox.getPreferredSize().height));
        setTooltip(OVERRIDE_OPACITY_MODE_TOOLTIP, overrideOpacityModeLabel, overrideOpacityModeBox);
        overrideOpacityModeBox.addActionListener(event -> overrideOpacityModeChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(overrideOpacityModeLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(overrideOpacityModeBox);

        JLabel overrideOpacityLabel = new JLabel("Override Opacity");
        overrideOpacityLabel.setFont(FontManager.getRunescapeFont());
        overrideOpacityLabel.setAlignmentX(LEFT_ALIGNMENT);
        overrideOpacitySlider.setOpaque(false);
        setTooltip(OVERRIDE_OPACITY_TOOLTIP, overrideOpacityLabel, overrideOpacitySlider);
        setSpinnerTooltip(OVERRIDE_OPACITY_TOOLTIP, overrideOpacitySpinner);
        overrideOpacitySlider.addChangeListener(event -> overrideOpacitySliderChanged());
        overrideOpacitySpinner.addChangeListener(event -> overrideOpacitySpinnerChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(overrideOpacityLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(createSliderRow(overrideOpacitySlider, overrideOpacitySpinner));
        add(content, BorderLayout.CENTER);

        //temporary while this is in development, as it will not all be released together.
        content.add(Box.createVerticalStrut(24));
        JLabel comingSoon = new JLabel("More editing options coming soon");
        comingSoon.setFont(FontManager.getRunescapeFont());
        comingSoon.setAlignmentX(LEFT_ALIGNMENT);
        content.add(comingSoon);

        saveTimer = new Timer(200, event -> savePendingTitle());
        saveTimer.setRepeats(false);
        settingsTimer = new Timer(200, event -> savePendingSettings());
        settingsTimer.setRepeats(false);
        titleField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                titleChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                titleChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                titleChanged();
            }
        });
    }

    private static JSpinner createSpinner(SpinnerNumberModel model, String pattern) {
        JSpinner spinner = new JSpinner(model);
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, pattern);
        editor.getTextField().setColumns(SPINNER_COLUMNS);
        spinner.setEditor(editor);
        return spinner;
    }

    /** A slider that fills the row with its number input on the right. */
    private static JPanel createSliderRow(JSlider slider, JSpinner spinner) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(slider, BorderLayout.CENTER);
        row.add(spinner, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static void setTooltip(String text, JComponent... components) {
        for (JComponent component : components) {
            component.setToolTipText(text);
        }
    }

    /** The text field inside a spinner has its own tooltip, so both need setting. */
    private static void setSpinnerTooltip(String text, JSpinner spinner) {
        spinner.setToolTipText(text);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setToolTipText(text);
    }

    public void setPack(TilePack pack) {
        flushPendingTitle();
        packId = pack.id;
        defaultColorButton.setColor(resolveDefaultColor(pack));
        updatingField = true;
        try {
            titleField.setText(pack.packName == null ? "" : pack.packName);
            int fillOpacity = resolveFillOpacity(pack);
            fillOpacitySlider.setValue(fillOpacity);
            fillOpacitySpinner.setValue(fillOpacity);
            double borderWidth = resolveBorderWidth(pack);
            borderWidthSlider.setValue(toBorderWidthSteps(borderWidth));
            borderWidthSpinner.setValue(borderWidth);
            overrideOpacityModeBox.setSelectedItem(resolveOverrideOpacityMode(pack));
            int overrideOpacity = resolveOverrideOpacity(pack);
            overrideOpacitySlider.setValue(overrideOpacity);
            overrideOpacitySpinner.setValue(overrideOpacity);
        } finally {
            updatingField = false;
        }
    }

    public Integer getPackId() {
        return packId;
    }

    public void clearPack() {
        cancelPendingTitle();
        packId = null;
    }

    private Color resolveDefaultColor(TilePack pack) {
        if (pack.defaultColor != null) {
            return pack.defaultColor;
        }
        if (config.overrideColorActive()) {
            return config.overrideColor();
        }
        return Color.YELLOW;
    }

    /** The pack's own fill opacity when customized, otherwise the plugin config default. */
    private int resolveFillOpacity(TilePack pack) {
        int fillOpacity = pack.fillOpacity != null ? pack.fillOpacity : config.fillOpacity();
        return Math.max(0, Math.min(MAX_FILL_OPACITY, fillOpacity));
    }

    /** The pack's own border width when customized, otherwise the plugin config default. */
    private double resolveBorderWidth(TilePack pack) {
        double borderWidth = pack.borderWidth != null ? pack.borderWidth : config.borderWidth();
        return Math.max(0, Math.min(MAX_BORDER_WIDTH, borderWidth));
    }

    private static int toBorderWidthSteps(double borderWidth) {
        int steps = (int) Math.round(borderWidth / BORDER_WIDTH_STEP);
        return Math.max(0, Math.min(MAX_BORDER_WIDTH_STEPS, steps));
    }

    /** The pack's own override opacity mode when customized, otherwise the plugin config default. */
    private OverrideOpacityMode resolveOverrideOpacityMode(TilePack pack) {
        return pack.overrideOpacityMode != null ? pack.overrideOpacityMode : config.overrideOpacityMode();
    }

    /** The pack's own override opacity when customized, otherwise the plugin config default. */
    private int resolveOverrideOpacity(TilePack pack) {
        int overrideOpacity = pack.overrideOpacity != null ? pack.overrideOpacity : config.overrideOpacity();
        return Math.max(0, Math.min(MAX_OVERRIDE_OPACITY, overrideOpacity));
    }

    // TODO: should probably move down into PreviewButton
    private void openColorPicker() {
        if (packId == null) {
            return;
        }

        Integer selectedPackId = packId;
        TilePack pack = tilePackManager.getTilePacks().get(selectedPackId);
        if (pack == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            RuneliteColorPicker colorPicker = colorPickerManager.create(
                    SwingUtilities.windowForComponent(this), resolveDefaultColor(pack), "New Tile Color", false);
            colorPicker.setLocationRelativeTo(this);
            colorPicker.setOnClose(color -> {
                if (color == null || !selectedPackId.equals(packId)) {
                    return;
                }
                TilePack currentPack = tilePackManager.getTilePacks().get(selectedPackId);
                if (currentPack == null) {
                    return;
                }
                tilePackManager.updatePackDefaultColor(selectedPackId, color);
                defaultColorButton.setColor(color);
            });
            colorPicker.setVisible(true);
        });
    }

    private void fillOpacitySliderChanged() {
        if (updatingField) {
            return;
        }
        updatingField = true;
        try {
            fillOpacitySpinner.setValue(fillOpacitySlider.getValue());
        } finally {
            updatingField = false;
        }
        // Saved on release, not on every drag step
        if (packId == null || fillOpacitySlider.getValueIsAdjusting()) {
            return;
        }
        fillOpacitySavePending = true;
        flushPendingSettings();
    }

    private void fillOpacitySpinnerChanged() {
        if (updatingField) {
            return;
        }
        updatingField = true;
        try {
            fillOpacitySlider.setValue(((Number) fillOpacitySpinner.getValue()).intValue());
        } finally {
            updatingField = false;
        }
        if (packId == null) {
            return;
        }
        fillOpacitySavePending = true;
        settingsTimer.restart();
    }

    private void borderWidthSliderChanged() {
        if (updatingField) {
            return;
        }
        updatingField = true;
        try {
            borderWidthSpinner.setValue(borderWidthSlider.getValue() * BORDER_WIDTH_STEP);
        } finally {
            updatingField = false;
        }
        // Saved on release, not on every drag step
        if (packId == null || borderWidthSlider.getValueIsAdjusting()) {
            return;
        }
        borderWidthSavePending = true;
        flushPendingSettings();
    }

    private void borderWidthSpinnerChanged() {
        if (updatingField) {
            return;
        }
        // The slider only has half pixel steps, so it shows the nearest one and never writes back to the spinner
        updatingField = true;
        try {
            borderWidthSlider.setValue(toBorderWidthSteps(((Number) borderWidthSpinner.getValue()).doubleValue()));
        } finally {
            updatingField = false;
        }
        if (packId == null) {
            return;
        }
        borderWidthSavePending = true;
        settingsTimer.restart();
    }

    private void overrideOpacityModeChanged() {
        if (updatingField || packId == null) {
            return;
        }
        overrideOpacityModeSavePending = true;
        flushPendingSettings();
    }

    private void overrideOpacitySliderChanged() {
        if (updatingField) {
            return;
        }
        updatingField = true;
        try {
            overrideOpacitySpinner.setValue(overrideOpacitySlider.getValue());
        } finally {
            updatingField = false;
        }
        // Saved on release, not on every drag step
        if (packId == null || overrideOpacitySlider.getValueIsAdjusting()) {
            return;
        }
        overrideOpacitySavePending = true;
        flushPendingSettings();
    }

    private void overrideOpacitySpinnerChanged() {
        if (updatingField) {
            return;
        }
        updatingField = true;
        try {
            overrideOpacitySlider.setValue(((Number) overrideOpacitySpinner.getValue()).intValue());
        } finally {
            updatingField = false;
        }
        if (packId == null) {
            return;
        }
        overrideOpacitySavePending = true;
        settingsTimer.restart();
    }

    private void titleChanged() {
        if (!updatingField && packId != null) {
            titleSavePending = true;
            saveTimer.restart();
        }
    }

    private void savePendingTitle() {
        if (titleSavePending && packId != null) {
            titleSavePending = false;
            tilePackManager.updatePackTitle(packId, titleField.getText());
        }
    }

    /**
     * Saves the per-pack setting edits that are waiting. A value equal to what the pack already shows is
     * skipped, so a click that changes nothing does not make the pack stop following the config default.
     */
    private void savePendingSettings() {
        TilePack pack = packId == null ? null : tilePackManager.getTilePacks().get(packId);
        boolean saved = false;

        if (pack != null && fillOpacitySavePending) {
            int fillOpacity = ((Number) fillOpacitySpinner.getValue()).intValue();
            if (fillOpacity != resolveFillOpacity(pack)) {
                tilePackManager.updatePackFillOpacity(packId, fillOpacity);
                saved = true;
            }
        }
        if (pack != null && borderWidthSavePending) {
            double borderWidth = ((Number) borderWidthSpinner.getValue()).doubleValue();
            if (borderWidth != resolveBorderWidth(pack)) {
                tilePackManager.updatePackBorderWidth(packId, borderWidth);
                saved = true;
            }
        }
        if (pack != null && overrideOpacityModeSavePending) {
            OverrideOpacityMode mode = (OverrideOpacityMode) overrideOpacityModeBox.getSelectedItem();
            if (mode != null && mode != resolveOverrideOpacityMode(pack)) {
                tilePackManager.updatePackOverrideOpacityMode(packId, mode);
                saved = true;
            }
        }
        if (pack != null && overrideOpacitySavePending) {
            int overrideOpacity = ((Number) overrideOpacitySpinner.getValue()).intValue();
            if (overrideOpacity != resolveOverrideOpacity(pack)) {
                tilePackManager.updatePackOverrideOpacity(packId, overrideOpacity);
                saved = true;
            }
        }

        fillOpacitySavePending = false;
        borderWidthSavePending = false;
        overrideOpacityModeSavePending = false;
        overrideOpacitySavePending = false;
        if (saved) {
            pointManager.loadPoints();
        }
    }

    private void flushPendingSettings() {
        settingsTimer.stop();
        savePendingSettings();
    }

    /** Stops the debounce timers and immediately saves any outstanding title or setting edit. */
    public void flushPendingTitle() {
        saveTimer.stop();
        savePendingTitle();
        flushPendingSettings();
    }

    /** Cancels debounced edits that must not be written to a newly active profile. */
    public void cancelPendingTitle() {
        titleSavePending = false;
        saveTimer.stop();
        fillOpacitySavePending = false;
        borderWidthSavePending = false;
        overrideOpacityModeSavePending = false;
        overrideOpacitySavePending = false;
        settingsTimer.stop();
    }
}