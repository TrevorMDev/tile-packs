package com.tilepacks.panel.editor.actions;

import net.runelite.client.ui.FontManager;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.BiConsumer;

/**
 * A labelled row with a slider and a number input, kept in sync with each other.
 * Label, slider and number share one line to keep the panel short, leaving room for more settings.
 * The slider counts in steps of sliderStep, the number input holds the exact value.
 */
public abstract class SliderSpinnerControl extends JPanel {
    private static final int SPINNER_COLUMNS = 3;
    // The same for every row so the sliders line up
    private static final int LABEL_WIDTH = 50;
    private static final int SLIDER_WIDTH = 70;

    private final JLabel label = new JLabel();
    private final JSlider slider;
    private final JSpinner spinner;
    private final double sliderStep;
    private boolean updating;

    /**
     * @param onChange called for user changes with the new value and whether the save should be debounced
     */
    protected SliderSpinnerControl(SpinnerNumberModel model, String pattern, double sliderStep,
                                   String tooltip, BiConsumer<Number, Boolean> onChange) {
        super(new BorderLayout(6, 0));
        this.sliderStep = sliderStep;
        slider = new JSlider(0, toSteps(((Number) model.getMaximum()).doubleValue()));
        spinner = new JSpinner(model);
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, pattern);
        editor.getTextField().setColumns(SPINNER_COLUMNS);
        spinner.setEditor(editor);
        spinner.setBackground(InputStyle.BACKGROUND);
        // The arrow buttons have their own color
        String fill = InputStyle.hex(InputStyle.BACKGROUND);
        spinner.putClientProperty(InputStyle.KEY, "buttonBackground: " + fill + "; borderColor: " + fill);

        setOpaque(false);
        slider.setOpaque(false);
        // No focus ring around the thumb, inputs should not grow when used
        slider.putClientProperty(InputStyle.KEY, "focusWidth: 0");
        slider.setPreferredSize(new Dimension(SLIDER_WIDTH, slider.getPreferredSize().height));
        label.setFont(FontManager.getRunescapeFont());
        label.setPreferredSize(new Dimension(LABEL_WIDTH, label.getPreferredSize().height));
        label.setToolTipText(tooltip);
        slider.setToolTipText(tooltip);
        spinner.setToolTipText(tooltip);
        // The text field inside a spinner has its own tooltip
        editor.getTextField().setToolTipText(tooltip);
        add(label, BorderLayout.WEST);
        add(slider, BorderLayout.CENTER);
        add(spinner, BorderLayout.EAST);

        slider.addChangeListener(event -> {
            if (updating) {
                return;
            }
            update(() -> spinner.setValue(fromSteps(slider.getValue())));
            // Saved on release, not on every drag step
            if (!slider.getValueIsAdjusting()) {
                onChange.accept((Number) spinner.getValue(), false);
            }
        });
        spinner.addChangeListener(event -> {
            if (updating) {
                return;
            }
            Number value = (Number) spinner.getValue();
            // The slider shows the nearest step and never writes back to the spinner
            update(() -> slider.setValue(toSteps(value.doubleValue())));
            onChange.accept(value, true);
        });
    }

    /** Sets the text shown in front of the slider. */
    public void setLabel(String text) {
        label.setText(text);
    }

    /** A disabled panel does not disable its children, so pass it on. */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        label.setEnabled(enabled);
        slider.setEnabled(enabled);
        spinner.setEnabled(enabled);
    }

    /** Converts a slider position to the value type the spinner model holds. */
    protected abstract Number fromSteps(int steps);

    /** Shows a value without reporting it as a user change. */
    protected void show(Number value) {
        update(() -> {
            slider.setValue(toSteps(value.doubleValue()));
            spinner.setValue(value);
        });
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private int toSteps(double value) {
        return (int) Math.round(value / sliderStep);
    }

    private void update(Runnable change) {
        updating = true;
        try {
            change.run();
        } finally {
            updating = false;
        }
    }
}
