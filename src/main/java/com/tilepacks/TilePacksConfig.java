package com.tilepacks;

import net.runelite.client.config.*;

import java.awt.*;

@ConfigGroup(TilePacksConfig.GROUP)
public interface TilePacksConfig extends Config {
    String GROUP = "tilepacks";

    @ConfigItem(
            keyName = "hidePlugin",
            name = "Hide on toolbar",
            description = "When checked, the plugin will not appear in the tool bar"
    )
    default boolean hidePlugin() {
        return false;
    }

    @ConfigItem(
            keyName = "showLabels",
            name = "Show Labels",
            description = "When checked, labels will render as defined in each pack"
    )
    default boolean showLabels() {
        return true;
    }

    @ConfigItem(
            keyName = "overrideColorActive",
            name = "Override Color Active",
            description = "When checked, all tiles will render as the selected color"
    )
    default boolean overrideColorActive() {
        return false;
    }

    @Alpha
    @ConfigItem(
            keyName = "overrideColor",
            name = "Override Color",
            description = "If Use Override Color is checked, all tiles will be this color."
    )
    default Color overrideColor() {
        return Color.YELLOW;
    }

    @ConfigItem(
            keyName = "drawTilesOnMinimmap",
            name = "Draw tiles on minimap",
            description = "Configures whether tile packs tiles should be drawn on minimap"
    )
    default boolean drawTilesOnMinimmap() {
        return false;
    }

    @ConfigItem(
            keyName = "borderWidth",
            name = "Default Border Width",
            description = "Default width of the marked tile border. Each pack can set its own in the pack editor"
    )
    default double borderWidth() {
        return 2;
    }

    @ConfigItem(
            keyName = "fillOpacity",
            name = "Default Fill Opacity",
            description = "Default opacity of the tile fill color. Each pack can set its own in the pack editor"
    )
    default int fillOpacity() {
        return 50;
    }

    @Range(min = 0, max = 100)
    @ConfigItem(
            keyName = "overrideOpacity",
            name = "Default Override Opacity",
            description = "Default opacity (0-100) used by the override opacity mode. Each pack can set its own in the pack editor"
    )
    default int overrideOpacity() {
        return 100;
    }

    @ConfigItem(
            keyName = "overrideOpacityMode",
            name = "Default Override Opacity Mode",
            description = "Default mode. Off: No override. All: Always use Override. Cap: Opacity reduced to Override, but not raised if lower. Each pack can set its own in the pack editor"
    )
    default OverrideOpacityMode overrideOpacityMode() {
        return OverrideOpacityMode.OFF;
    }

    enum OverrideOpacityMode {
        OFF("Off"),
        ALL("All"),
        CAP("Cap");

        private final String label;

        OverrideOpacityMode(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}