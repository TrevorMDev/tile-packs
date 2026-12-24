package com.tilepacks.panel.editor;

import net.runelite.client.ui.FontManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;

/** A heading with its control underneath. */
class EditorSection extends JPanel {
    EditorSection(String title, String tooltip, JComponent control) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);

        JLabel label = new JLabel(title);
        label.setFont(FontManager.getRunescapeFont());
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setToolTipText(tooltip);
        control.setAlignmentX(LEFT_ALIGNMENT);

        add(label);
        add(Box.createVerticalStrut(6));
        add(control);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
