package com.tilepacks.ui.panel.editor;

import com.tilepacks.PointManager;
import com.tilepacks.TilePackManager;
import com.tilepacks.TilePacksConfig;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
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
    private static final String FILL_OPACITY_TEXT = "Fill Opacity: ";
    // The border width slider counts half pixel steps, so 20 steps is 10 pixels
    private static final double BORDER_WIDTH_STEP = 0.5;
    private static final int MAX_BORDER_WIDTH_STEPS = 20;
    private static final String BORDER_WIDTH_TEXT = "Border Width: ";

    private final TilePackManager tilePackManager;
    private final PointManager pointManager;
    private final ColorPickerManager colorPickerManager;
    private final TilePacksConfig config;
    private final TilePacksContainerPanel rootPanel;
    private final JTextField titleField = new JTextField();
    private final PreviewButton defaultColorButton = new PreviewButton();
    private final JLabel fillOpacityLabel = new JLabel();
    private final JSlider fillOpacitySlider = new JSlider(0, MAX_FILL_OPACITY);
    private final JLabel borderWidthLabel = new JLabel();
    private final JSlider borderWidthSlider = new JSlider(0, MAX_BORDER_WIDTH_STEPS);
    private final Timer saveTimer;

    private Integer packId;
    private boolean updatingField;
    private volatile boolean titleSavePending;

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
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(titleField);
        JLabel colorLabel = new JLabel("Default Tile Color");
        colorLabel.setFont(FontManager.getRunescapeFont());
        colorLabel.setAlignmentX(LEFT_ALIGNMENT);
        defaultColorButton.setAlignmentX(LEFT_ALIGNMENT);
        defaultColorButton.setToolTipText("Choose the default color for new tiles in this pack");
        defaultColorButton.addActionListener(event -> openColorPicker());
        content.add(Box.createVerticalStrut(12));
        content.add(colorLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(defaultColorButton);

        fillOpacityLabel.setFont(FontManager.getRunescapeFont());
        fillOpacityLabel.setAlignmentX(LEFT_ALIGNMENT);
        fillOpacitySlider.setOpaque(false);
        fillOpacitySlider.setAlignmentX(LEFT_ALIGNMENT);
        fillOpacitySlider.setToolTipText("Opacity of the tile fill for this pack (0-255)");
        fillOpacitySlider.addChangeListener(event -> fillOpacityChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(fillOpacityLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(fillOpacitySlider);

        borderWidthLabel.setFont(FontManager.getRunescapeFont());
        borderWidthLabel.setAlignmentX(LEFT_ALIGNMENT);
        borderWidthSlider.setOpaque(false);
        borderWidthSlider.setAlignmentX(LEFT_ALIGNMENT);
        borderWidthSlider.setToolTipText("Width of the tile border for this pack (0-10)");
        borderWidthSlider.addChangeListener(event -> borderWidthChanged());
        content.add(Box.createVerticalStrut(12));
        content.add(borderWidthLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(borderWidthSlider);
        add(content, BorderLayout.CENTER);

        //temporary while this is in development, as it will not all be released together.
        content.add(Box.createVerticalStrut(24));
        JLabel comingSoon = new JLabel("More editing options coming soon");
        comingSoon.setFont(FontManager.getRunescapeFont());
        comingSoon.setAlignmentX(LEFT_ALIGNMENT);
        content.add(comingSoon);

        saveTimer = new Timer(200, event -> savePendingTitle());
        saveTimer.setRepeats(false);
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

    public void setPack(TilePack pack) {
        flushPendingTitle();
        packId = pack.id;
        defaultColorButton.setColor(resolveDefaultColor(pack));
        updatingField = true;
        try {
            titleField.setText(pack.packName == null ? "" : pack.packName);
            int fillOpacity = resolveFillOpacity(pack);
            fillOpacitySlider.setValue(fillOpacity);
            showFillOpacity(fillOpacity);
            int borderWidthSteps = resolveBorderWidthSteps(pack);
            borderWidthSlider.setValue(borderWidthSteps);
            showBorderWidth(borderWidthSteps);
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

    private void showFillOpacity(int fillOpacity) {
        fillOpacityLabel.setText(FILL_OPACITY_TEXT + fillOpacity);
    }

    /** The pack's own border width when customized, otherwise the plugin config default, as slider steps. */
    private int resolveBorderWidthSteps(TilePack pack) {
        double borderWidth = pack.borderWidth != null ? pack.borderWidth : config.borderWidth();
        int steps = (int) Math.round(borderWidth / BORDER_WIDTH_STEP);
        return Math.max(0, Math.min(MAX_BORDER_WIDTH_STEPS, steps));
    }

    private void showBorderWidth(int borderWidthSteps) {
        borderWidthLabel.setText(BORDER_WIDTH_TEXT + String.format("%.1f", borderWidthSteps * BORDER_WIDTH_STEP));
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

    private void fillOpacityChanged() {
        int fillOpacity = fillOpacitySlider.getValue();
        showFillOpacity(fillOpacity);
        // Saved on release, not on every drag step
        if (updatingField || packId == null || fillOpacitySlider.getValueIsAdjusting()) {
            return;
        }
        tilePackManager.updatePackFillOpacity(packId, fillOpacity);
        pointManager.loadPoints();
    }

    private void borderWidthChanged() {
        int borderWidthSteps = borderWidthSlider.getValue();
        showBorderWidth(borderWidthSteps);
        // Saved on release, not on every drag step
        if (updatingField || packId == null || borderWidthSlider.getValueIsAdjusting()) {
            return;
        }
        tilePackManager.updatePackBorderWidth(packId, borderWidthSteps * BORDER_WIDTH_STEP);
        pointManager.loadPoints();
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

    /** Stops the debounce timer and synchronously saves the current field value if needed. */
    public void flushPendingTitle() {
        saveTimer.stop();
        savePendingTitle();
    }

    /** Cancels a debounced edit that must not be written to a newly active profile. */
    public void cancelPendingTitle() {
        titleSavePending = false;
        saveTimer.stop();
    }
}