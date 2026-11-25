package com.tilepacks.data;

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
}