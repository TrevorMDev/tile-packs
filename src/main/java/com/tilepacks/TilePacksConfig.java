package com.tilepacks;

import net.runelite.client.config.*;

import java.awt.*;

@ConfigGroup(TilePacksConfig.GROUP)
public interface TilePacksConfig extends Config {
    String GROUP = "tilepacks";

    // Upper bounds shared by the config, the pack editor and the overlay so a value is valid in all three.
    int MAX_FILL_OPACITY = 255;
    // @Range only applies to int items (the config panel ignores it for double), so the editor and overlay enforce this one.
    double MAX_BORDER_WIDTH = 10;
    int MAX_OVERRIDE_OPACITY = 100;

    @Alpha
    @ConfigItem(
            keyName = "overrideColor",
            name = "Default Color",
            description = "Becomes the default color of a pack when a new pack is created.",
            position = 1
    )
    default Color overrideColor() {
        return Color.YELLOW;
    }

    @ConfigItem(
            keyName = "overrideColorActive",
            name = "Use Color For All",
            description = "When checked, all packs will use the default color for all tiles by default.  Per pack setting supersedes this config.",
            position = 2
    )
    default boolean overrideColorActive() {
        return false;
    }

    @Range(min = 0, max = MAX_FILL_OPACITY)
    @ConfigItem(
            keyName = "fillOpacity",
            name = "Fill Opacity",
            description = "Opacity of the tile fill (0-255). Per pack setting supersedes this config.",
            position = 3
    )
    default int fillOpacity() {
        return 50;
    }

    @ConfigItem(
            keyName = "borderWidth",
            name = "Border Width",
            description = "Width of the marked tile border (0-10). Per pack setting supersedes this config.",
            position = 4
    )
    default double borderWidth() {
        return 2;
    }

    @ConfigItem(
            keyName = "overrideOpacityMode",
            name = "Border Opacity Mode",
            description = "Off: No override. All: Always use Override. Cap: Opacity reduced to Override, but not raised if lower. Per pack setting supersedes this config.",
            position = 5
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

    @Range(min = 0, max = MAX_OVERRIDE_OPACITY)
    @ConfigItem(
            keyName = "overrideOpacity",
            name = "Override Opacity",
            description = "opacity (0-100) used by the override opacity mode. Per pack setting supersedes this config.",
            position = 6
    )
    default int overrideOpacity() {
        return 100;
    }

    @ConfigItem(
            keyName = "showLabels",
            name = "Show Labels",
            description = "When checked, tile labels will render. Per pack setting supersedes this config.",
            position = 7
    )
    default boolean showLabels() {
        return true;
    }

    //TODO fix this typo one day, needs a migration to support.
    @ConfigItem(
            keyName = "drawTilesOnMinimmap",
            name = "Draw Tiles on Minimap",
            description = "When checked, tiles are drawn on the minimap. Per pack setting supersedes this config.",
            position = 8
    )
    default boolean drawTilesOnMinimmap() {
        return false;
    }

    @ConfigItem(
            keyName = "hidePlugin",
            name = "Hide on toolbar",
            description = "When checked, the plugin will not appear in the tool bar",
            position = 9
    )
    default boolean hidePlugin() {
        return false;
    }
}