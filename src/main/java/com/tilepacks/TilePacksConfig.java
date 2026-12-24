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
            name = "Default Show Labels",
            description = "Default for packs: when checked, tile labels render as defined in each pack. Each pack can set its own in the pack editor"
    )
    default boolean showLabels() {
        return true;
    }

    @ConfigItem(
            keyName = "overrideColorActive",
            name = "Default Override Color Active",
            description = "Default for packs: when checked, all tiles of a pack render in the pack's default color. Each pack can set its own in the pack editor"
    )
    default boolean overrideColorActive() {
        return false;
    }

    @Alpha
    @ConfigItem(
            keyName = "overrideColor",
            name = "Default Override Color",
            description = "Color used for packs that have no default color of their own: for new tiles, tiles without a color, and packs with override color active"
    )
    default Color overrideColor() {
        return Color.YELLOW;
    }

    @ConfigItem(
            keyName = "drawTilesOnMinimmap",
            name = "Default Draw Tiles on Minimap",
            description = "Default for packs: whether tiles are drawn on the minimap. Each pack can set its own in the pack editor"
    )
    default boolean drawTilesOnMinimmap() {
        return false;
    }

    @ConfigItem(
            keyName = "borderWidth",
            name = "Default Border Width",
            description = "Default width of the marked tile border (0-10). Each pack can set its own in the pack editor"
    )
    default double borderWidth() {
        return 2;
    }

    @Range(min = 0, max = MAX_FILL_OPACITY)
    @ConfigItem(
            keyName = "fillOpacity",
            name = "Default Fill Opacity",
            description = "Default opacity of the tile fill color (0-255). Each pack can set its own in the pack editor"
    )
    default int fillOpacity() {
        return 50;
    }

    @Range(min = 0, max = MAX_OVERRIDE_OPACITY)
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