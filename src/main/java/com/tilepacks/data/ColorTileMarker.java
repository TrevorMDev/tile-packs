package com.tilepacks.data;

import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

import javax.annotation.Nullable;
import java.awt.*;

/**
 * Used to denote marked tiles and their colors.
 * Note: This is not used for serialization of ground markers; see {@link GroundMarkerPoint}
 */
@Value
public class ColorTileMarker {
    private WorldPoint worldPoint;
    /** The tile's own color, or its pack's default color. Null when neither exists, so the config override color applies. */
    @Nullable
    private Color color;
    @Nullable
    private String label;
    /** The pack's own fill alpha (0-255). Null means the pack has not customized it, so the config default applies. */
    @Nullable
    private Integer fillOpacity;
    /** The pack's own border width in pixels. Null means the pack has not customized it, so the config default applies. */
    @Nullable
    private Double borderWidth;
    /** The pack's own override opacity (0-100). Null means the pack has not customized it, so the config default applies. */
    @Nullable
    private Integer overrideOpacity;
    /** The pack's own override opacity mode. Null means the pack has not customized it, so the config default applies. */
    @Nullable
    private OverrideOpacityMode overrideOpacityMode;
    /** The pack's default color. Null means the pack has none, so the config override color applies. */
    @Nullable
    private Color defaultColor;
    /** Whether the pack draws every tile in its default color. Null means not customized, so the config default applies. */
    @Nullable
    private Boolean overrideColorActive;
    /** Whether the pack draws its tiles on the minimap. Null means not customized, so the config default applies. */
    @Nullable
    private Boolean drawTilesOnMinimap;
    /** Whether the pack shows its tile labels. Null means not customized, so the config default applies. */
    @Nullable
    private Boolean showLabels;
}