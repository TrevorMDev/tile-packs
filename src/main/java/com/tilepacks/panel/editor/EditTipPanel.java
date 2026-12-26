package com.tilepacks.panel.editor;

import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Explains how to edit tiles, which nothing else in the panel reveals.
 * Sits above the settings so it is seen first. Closing it hides it for good, on every pack.
 */
class EditTipPanel extends JPanel {
    // Fixed line breaks, because a wrapping label can't size itself inside the editor layout
    private static final String TEXT =
            "<html>Shift + right-click a<br>tile in game to mark,<br>remove, or add a label</html>";

    EditTipPanel(Runnable onDismiss) {
        super(new BorderLayout(6, 0));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        // The gap below is part of the tip, so it disappears together with it
        setBorder(new CompoundBorder(
                new EmptyBorder(0, 0, 8, 0),
                new CompoundBorder(new LineBorder(ColorScheme.BRAND_ORANGE), new EmptyBorder(6, 8, 6, 4))));

        JLabel text = new JLabel(TEXT);
        text.setFont(FontManager.getRunescapeFont());
        add(text, BorderLayout.CENTER);

        JButton close = new JButton("X");
        close.setFont(FontManager.getRunescapeBoldFont());
        close.setForeground(Color.WHITE);
        close.setContentAreaFilled(false);
        close.setBorder(new EmptyBorder(0, 4, 2, 4));
        close.setFocusable(false);
        close.setToolTipText("Don't show this tip again");
        close.addActionListener(event -> {
            setVisible(false);
            onDismiss.run();
        });

        // Keeps the X in the top corner
        JPanel closeHolder = new JPanel(new BorderLayout());
        closeHolder.setOpaque(false);
        closeHolder.add(close, BorderLayout.NORTH);
        add(closeHolder, BorderLayout.EAST);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
