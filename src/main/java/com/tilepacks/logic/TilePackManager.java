package com.tilepacks.logic;

import com.google.common.base.Strings;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.TilePacksPlugin;
import com.tilepacks.data.GroundMarkerPoint;
import com.tilepacks.data.TilePack;
import lombok.Value;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.Keybind;

import javax.annotation.Nullable;
import javax.inject.Inject;
import java.awt.Color;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * This class is responsible for all functions that interface with or modify tile packs
 */
@Slf4j
@Value
public class TilePackManager {
    private static final String CONFIG_GROUP = "tilePacks";
    private static final String CUSTOM_ID = "customId";
    private static final String PACK_PREFIX = "pack_";
    private static final String PACKS_PREFIX = "packs";
    private static final String EDIT_TIP_DISMISSED = "editTipDismissed";
    private static final Type TILE_LIST_TYPE = new TypeToken<List<GroundMarkerPoint>>() {
    }.getType();

    @NonFinal
    Map<Integer, TilePack> tilePacks = new HashMap<Integer, TilePack>();
    @NonFinal
    List<Integer> enabledPacks = new ArrayList<Integer>();
    //These are the default packs that the user has edited, which makes a clone of the default.
    @NonFinal
    Set<Integer> fullOverridePackIds = new HashSet<Integer>();

    Gson gson;
    ConfigManager configManager;
    TilePacksConfig config;

    @Inject
    public TilePackManager(Gson gson, ConfigManager configManager, TilePacksConfig config) {
        this.gson = gson;
        this.configManager = configManager;
        this.config = config;

        this.loadEnabledPacks();
        this.loadPacks();
    }

    //loads the packs from the json file
    private void loadPacks() {
        try (InputStream in = TilePacksPlugin.class.getResourceAsStream("tilePacks.jsonc")) {
            final InputStreamReader data = new InputStreamReader(in, StandardCharsets.UTF_8);
            final Type type = new TypeToken<Map<Integer, TilePack>>() {
            }.getType();
            Map<Integer, TilePack> parsed = gson.fromJson(data, type);
            for (TilePack savedPack : loadSavedPacks().values()) {
                TilePack resourcePack = parsed.get(savedPack.id);
                if (savedPack.isFullRecord()) {
                    parsed.put(savedPack.id, savedPack);
                    fullOverridePackIds.add(savedPack.id);
                } else if (resourcePack != null) {
                    // Packs in this path are not fully overridden because no tile edits have been made. So their configs only have the per pack saved items.
                    resourcePack.visible = savedPack.visible;
                    resourcePack.hotkey = savedPack.hotkey;
                }
            }
            for (TilePack pack : parsed.values()) {
                pack.parsedPackTiles = parseTiles(pack.packTiles);
                if (pack.parsedPackTiles == null) {
                    log.warn("Skipping tile pack {} because its tile data is invalid", pack.id);
                }
            }
            parsed.values().removeIf(pack -> pack.parsedPackTiles == null);

            tilePacks = parsed;

            tilePacks = parsed;
        } catch (Exception e) {
            log.error("error loading packs from json, this is likely due to a bad json file.", e);
        }
    }

    private Map<Integer, TilePack> loadSavedPacks() {
        Map<Integer, TilePack> savedPacks = new HashMap<Integer, TilePack>();
        String wholePrefix = ConfigManager.getWholeKey(CONFIG_GROUP, null, PACK_PREFIX);
        for (String key : configManager.getConfigurationKeys(wholePrefix)) {
            String packId = key.substring(wholePrefix.length());
            try {
                Integer id = Integer.valueOf(packId);
                String json = configManager.getConfiguration(CONFIG_GROUP, PACK_PREFIX + id);
                TilePack pack = gson.fromJson(json, TilePack.class);
                if (pack != null) {
                    savedPacks.put(id, pack);
                }
            } catch (RuntimeException e) {
                log.warn("Unable to load tile pack config {}", key, e);
            }
        }
        return savedPacks;
    }

    /**
     * Parses a pack's tile JSON. Null entries are dropped.
     * @return an unmodifiable list, or null when the JSON is missing or unreadable
     */
    public List<GroundMarkerPoint> parseTiles(String packTiles) {
        if (packTiles == null) {
            return null;
        }

        try {
            List<GroundMarkerPoint> points = gson.fromJson(packTiles, TILE_LIST_TYPE);
            if (points == null) {
                return null;
            }
            List<GroundMarkerPoint> parsed = new ArrayList<>(points);
            parsed.removeIf(Objects::isNull);
            return parsed;
        } catch (RuntimeException e) {
            log.warn("Unable to parse tile data", e);
            return null;
        }
    }

    private void savePack(TilePack pack) {
        configManager.setConfiguration(CONFIG_GROUP, PACK_PREFIX + pack.id, gson.toJson(pack));
    }

    //saves a pack id to the saved config of enabled packs
    public void addEnabledPack(Integer packId) {
        enabledPacks.add(packId);

        String json = gson.toJson(enabledPacks);
        configManager.setConfiguration(CONFIG_GROUP, PACKS_PREFIX, json);
    }

    //removes a pack id from the saved config of enabled packs
    public void removeEnabledPack(Integer packId) {
        enabledPacks.remove(packId);
        if (enabledPacks.isEmpty()) {
            configManager.unsetConfiguration(CONFIG_GROUP, PACKS_PREFIX);
            return;
        }

        String json = gson.toJson(enabledPacks);
        configManager.setConfiguration(CONFIG_GROUP, PACKS_PREFIX, json);
    }

    //gets a list of all enabled pack ids
    private void loadEnabledPacks() {
        String json = configManager.getConfiguration(CONFIG_GROUP, PACKS_PREFIX);

        log.debug("json {}", json);
        if (Strings.isNullOrEmpty(json)) {
            return;
        }
        enabledPacks = gson.fromJson(json, new TypeToken<List<Integer>>() {
        }.getType());
    }

    //gets the custom id the user is currently on
    //each pack the user adds needs a unique index, so we need to manage that
    public Integer loadCustomId() {
        String json = configManager.getConfiguration(CONFIG_GROUP, CUSTOM_ID);

        if (Strings.isNullOrEmpty(json)) {
            //default to 9999 because we add 1, and I want it to start at an even 10k.
            return 9999;
        }
        return gson.fromJson(json, new TypeToken<Integer>() {
        }.getType());
    }

    /**
     * saves a custom pack to the users config, with the current plugin config defaults saved into it
     * @return the ID of the new pack
     */
    public Integer addCustomPack(String name, String tiles) {
        Integer customId = loadCustomId() + 1;
        TilePack pack = new TilePack(customId, name, tiles);
        pack.parsedPackTiles = parseTiles(tiles);
        pack.fillMissingSettings(config);
        savePack(pack);
        configManager.setConfiguration(CONFIG_GROUP, CUSTOM_ID, customId);

        addEnabledPack(pack.id);
        tilePacks.put(pack.id, pack);
        return pack.id;
    }

    //removes a custom pack from the users config
    public void removeCustomPack(Integer packId) {
        //unsubscribe the pack before removing it.
        removeEnabledPack(packId);
        configManager.unsetConfiguration(CONFIG_GROUP, PACK_PREFIX + packId);
        tilePacks.remove(packId);
    }

    public void updatePack(TilePack pack) {
        if (pack.id >= 10000 || fullOverridePackIds.contains(pack.id)) {
            savePack(pack);
        } else {
            savePack(new TilePack(pack.id, pack.visible, pack.hotkey));
        }
    }

    /**
     * Returns the manager-owned pack, creating a full saved override the first time a bundled pack is opened
     * for editing. Any setting the pack does not have yet is filled from the current plugin config defaults and
     * saved, so later changes to those defaults do not change the pack.
     */
    public TilePack preparePackForEditing(Integer packId) {
        TilePack pack = tilePacks.get(packId);
        if (pack == null) {
            return null;
        }

        boolean newOverride = packId < 10000 && !fullOverridePackIds.contains(packId);
        if (newOverride) {
            pack = copyAsFullOverride(pack);
        }

        boolean filled = pack.fillMissingSettings(config);
        if (newOverride || filled) {
            savePack(pack);
        }
        if (newOverride) {
            tilePacks.put(packId, pack);
            fullOverridePackIds.add(packId);
        }
        return pack;
    }

    private TilePack copyAsFullOverride(TilePack pack) { // TODO this looks like a duplicate of pack.fillMissingSettings, we should combine and only keep 1.
        TilePack override = new TilePack();
        override.id = pack.id;
        override.packName = pack.packName;
        override.link = pack.link;
        override.packTiles = pack.packTiles;
        override.parsedPackTiles = pack.parsedPackTiles;
        override.defaultColor = pack.defaultColor;
        override.overrideColorActive = pack.overrideColorActive;
        override.fillOpacity = pack.fillOpacity;
        override.borderWidth = pack.borderWidth;
        override.overrideOpacity = pack.overrideOpacity;
        override.overrideOpacityMode = pack.overrideOpacityMode;
        override.drawTilesOnMinimap = pack.drawTilesOnMinimap;
        override.showLabels = pack.showLabels;
        override.visible = pack.visible;
        override.hotkey = pack.hotkey;
        return override;
    }

    /** Updates only the title of the manager-owned pack and saves its complete record. */
    public void updatePackTitle(Integer packId, String title) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }

        pack.packName = title;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack default color */
    public void updatePackDefaultColor(Integer packId, Color color) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.defaultColor = color;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves whether the pack draws every tile in its default color */
    public void updatePackOverrideColorActive(Integer packId, boolean overrideColorActive) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.overrideColorActive = overrideColorActive;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack fill opacity (0-255) */
    public void updatePackFillOpacity(Integer packId, int fillOpacity) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.fillOpacity = fillOpacity;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack tile border width in pixels */
    public void updatePackBorderWidth(Integer packId, double borderWidth) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.borderWidth = borderWidth;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack override opacity (0-100) used by the override opacity mode */
    public void updatePackOverrideOpacity(Integer packId, int overrideOpacity) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.overrideOpacity = overrideOpacity;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack override opacity mode */
    public void updatePackOverrideOpacityMode(Integer packId, OverrideOpacityMode overrideOpacityMode) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.overrideOpacityMode = overrideOpacityMode;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves whether the pack draws its tiles on the minimap */
    public void updatePackDrawTilesOnMinimap(Integer packId, boolean drawTilesOnMinimap) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.drawTilesOnMinimap = drawTilesOnMinimap;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves whether the pack shows its tile labels */
    public void updatePackShowLabels(Integer packId, boolean showLabels) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }
        pack.showLabels = showLabels;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves tile JSON */
    public void updatePackTiles(Integer packId, List<GroundMarkerPoint> points) {
        TilePack pack = preparePackForEditing(packId);
        if (pack == null) {
            return;
        }

        List<GroundMarkerPoint> snapshot = new ArrayList<>(points);
        pack.packTiles = gson.toJson(snapshot, TILE_LIST_TYPE);
        pack.parsedPackTiles = snapshot;
        savePack(pack);
        fullOverridePackIds.add(packId);
    }

    /** Saves the per-pack hotkey. Null clears it. */
    public void updatePackHotkey(Integer packId, @Nullable Keybind hotkey) {
        TilePack pack = tilePacks.get(packId);
        if (pack == null) {
            return;
        }
        pack.hotkey = hotkey;
        updatePack(pack);
    }

    /**
     * Whether the user has closed the edit mode tip. Dismissal is permanent per user profile.
     */
    public boolean isEditTipDismissed() {
        return Boolean.parseBoolean(configManager.getConfiguration(CONFIG_GROUP, EDIT_TIP_DISMISSED));
    }

    public void dismissEditTip() {
        configManager.setConfiguration(CONFIG_GROUP, EDIT_TIP_DISMISSED, String.valueOf(true));
    }

    public boolean isPackEnabled(Integer packId) {
        return enabledPacks.contains(packId);
    }
}