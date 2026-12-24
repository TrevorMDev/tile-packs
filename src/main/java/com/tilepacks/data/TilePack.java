package com.tilepacks.data;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.config.Keybind;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.List;

/**
 * Represents all the data needed to make a TilePack
 */
public class TilePack {
    public Integer id;
    public String packName;
    /** A link to the source/guide point for the pack. Usually youtube or discord */
    public String link;
    public String packTiles;
    public transient List<GroundMarkerPoint> parsedPackTiles;
    /** The list view can show visible, invisible, or both types using the eye filters under the search bar. This boolean is which setting this pack has.  */
    public boolean visible = true; //TODO visible functionality is confusing and needs reworked.
    /** When the keybind for a pack is pressed, the pack will toggle between enabled and disabled. */
    @Nullable
    public Keybind hotkey;

    /* The values below here are nullable because bundled pack's will not have them, falling back to the plugin's default settings.
    *  Once a pack is edited, the default values will be snapshot and saved.
    */

    /** The color that new tiles will have when they are marked */
    @Nullable
    public Color defaultColor;
    /** When true every tile of this pack renders using the default color instead of the per tile color. */
    @Nullable
    public Boolean overrideColorActive;
    /** Fill alpha (0-255) */
    @Nullable
    public Integer fillOpacity;
    /** Tile border width in pixels */
    @Nullable
    public Double borderWidth;
    /** Opacity (0-100) used by the override opacity mode for this pack. */
    @Nullable
    public Integer overrideOpacity; //TODO should be branded as border opacity to not be confused with fill opacity
    /** Override opacity mode for this pack. */
    @Nullable
    public OverrideOpacityMode overrideOpacityMode; //TODO should be branded as border opacity to not be confused with fill opacity
    /** Whether this pack draws its tiles on the minimap. */
    @Nullable
    public Boolean drawTilesOnMinimap;
    /** Whether this pack shows its tile labels. */
    @Nullable
    public Boolean showLabels;

    public TilePack() {
    }

    public TilePack(Integer id, String packName, String packTiles) {
        this.id = id;
        this.packName = packName;
        this.packTiles = packTiles;
    }

    public TilePack(Integer id, String packName, String link, String packTiles) {
        this.id = id;
        this.packName = packName;
        this.link = link;
        this.packTiles = packTiles;
    }

    public TilePack(Integer id, boolean visible) {
        this.id = id;
        this.visible = visible;
    }

    public TilePack(Integer id, boolean visible, Keybind hotkey) {
        this.id = id;
        this.visible = visible;
        this.hotkey = hotkey;
    }

    public int indexOf(WorldPoint point) {
        for (int i = 0; i < parsedPackTiles.size(); i++) {
            if(parsedPackTiles.get(i).matchesLocation(point)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Whether this is a complete saved pack record (a custom pack or an edited bundled pack), as opposed to the
     * light record a bundled pack keeps for its visibility and hotkey only.
     */
    public boolean isFullRecord() {
        return packName != null || link != null || packTiles != null
                || defaultColor != null || overrideColorActive != null
                || fillOpacity != null || borderWidth != null
                || overrideOpacity != null || overrideOpacityMode != null
                || drawTilesOnMinimap != null || showLabels != null;
    }

    /**
     * Saves the current plugin config defaults into every setting this pack does not have yet, so later changes
     * to the plugin defaults do not change how the pack behaves. Settings the pack already has are left alone.
     * Out of range config values are clamped to the range the editor allows.
     *
     * @return true when at least one setting was filled in
     */
    public boolean fillMissingSettings(TilePacksConfig config) {
        boolean filled = false;
        if (defaultColor == null) {
            defaultColor = config.overrideColor();
            filled = true;
        }
        if (overrideColorActive == null) {
            overrideColorActive = config.overrideColorActive();
            filled = true;
        }
        if (fillOpacity == null) {
            fillOpacity = Math.max(0, Math.min(TilePacksConfig.MAX_FILL_OPACITY, config.fillOpacity()));
            filled = true;
        }
        if (borderWidth == null) {
            borderWidth = Math.max(0, Math.min(TilePacksConfig.MAX_BORDER_WIDTH, config.borderWidth()));
            filled = true;
        }
        if (overrideOpacity == null) {
            overrideOpacity = Math.max(0, Math.min(TilePacksConfig.MAX_OVERRIDE_OPACITY, config.overrideOpacity()));
            filled = true;
        }
        if (overrideOpacityMode == null) {
            overrideOpacityMode = config.overrideOpacityMode();
            filled = true;
        }
        if (drawTilesOnMinimap == null) {
            drawTilesOnMinimap = config.drawTilesOnMinimmap();
            filled = true;
        }
        if (showLabels == null) {
            showLabels = config.showLabels();
            filled = true;
        }
        return filled;
    }
}