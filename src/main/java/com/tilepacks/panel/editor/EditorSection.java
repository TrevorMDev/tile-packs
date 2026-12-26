package com.tilepacks.panel.editor;

import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * A titled box around one or more controls, each on its own full width row.
 * The boxes separate the groups of settings clearly. They are deliberately not collapsible.
 */
class EditorSection extends JPanel {
    private static final int PADDING = 8;

    EditorSection(String title, String tooltip, JComponent... controls) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ColorScheme.DARKER_GRAY_COLOR);
        setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        setAlignmentX(LEFT_ALIGNMENT);

        JLabel label = new JLabel(title);
        label.setFont(FontManager.getRunescapeBoldFont());
        label.setForeground(Color.WHITE);
        label.setToolTipText(tooltip);
        addRow(label);

        for (JComponent control : controls) {
            add(Box.createVerticalStrut(PADDING));
            addRow(control);
        }
    }

    /** The wrapper stretches controls such as buttons, which would otherwise keep their preferred width. */
    private void addRow(JComponent component) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(component, BorderLayout.CENTER);
        add(row);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
