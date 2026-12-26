package com.tilepacks.panel.editor.actions;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Dimension;
import java.util.function.Consumer;

/** UI control for the pack name. Only reports changes made by the user. */
public class TitleField extends JTextField {
    public static final String TOOLTIP = "The name shown for this pack in the pack list.";

    private final Consumer<String> onEdit;
    private boolean updating;

    public TitleField(Consumer<String> onEdit) {
        this.onEdit = onEdit;
        setBackground(InputStyle.BACKGROUND);
        putClientProperty(InputStyle.KEY, "borderColor: " + InputStyle.hex(InputStyle.BACKGROUND));
        setColumns(24);
        int height = getPreferredSize().height + 4;
        setPreferredSize(new Dimension(getPreferredSize().width, height));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        setToolTipText(TOOLTIP);

        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                edited();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                edited();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                edited();
            }
        });
    }

    public void setTitle(String title) {
        updating = true;
        try {
            setText(title);
        } finally {
            updating = false;
        }
    }

    private void edited() {
        if (!updating) {
            onEdit.accept(getText());
        }
    }
}
