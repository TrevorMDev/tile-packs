package com.tilepacks.data;

import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

import javax.annotation.Nullable;
import java.awt.*;

/**
 * This is the data for a specific tile.
 * Note: This is not used for serialization of ground markers; see {@link GroundMarkerPoint}
 */
@Value
public class ColorTileMarker {
    /** A map wide coordinate, with no region attached */
    WorldPoint worldPoint;
    /** The tile's color */
    @Nullable
    Color color;
    /** The tile's label */
    @Nullable
    String label;

    /* The values below here are not yet persisted per tile, but are instead populated from the pack or plugin defaults.
    * In a future update the values may be different per tile within a given pack.
    */

    /** The tile's fill alpha (0-255).*/
    @Nullable
    Integer fillOpacity;
    /** The tile's border width in pixels. */
    @Nullable
    Double borderWidth;
    /** The tile's override opacity (0-100). */
    @Nullable
    Integer overrideOpacity;
    /** The tile's override opacity mode. */
    @Nullable
    OverrideOpacityMode overrideOpacityMode;
    /** The tile's default color.  */
    @Nullable
    Color defaultColor; //TODO this shouldn't exist, default color should be a pack only concept.
    /** Whether the pack draws every tile in its default color. Null means not customized, so the config default applies. */
    @Nullable
    Boolean overrideColorActive; //TODO this shouldn't exist, this is a pack only concept. If this is checked at the pack level, the color variable here is simply unused.
    /** Whether the pack draws its tiles on the minimap. Null means not customized, so the config default applies. */
    @Nullable
    Boolean drawTilesOnMinimap; //TODO this can exist here, as it is plausible we will add a per tile setting for this. But it's name is wrong.
    /** Whether the pack shows its tile labels. Null means not customized, so the config default applies. */
    @Nullable
    Boolean showLabels; //TODO this shouldn't exist, pack only concept.
}