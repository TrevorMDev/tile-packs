package com.tilepacks.validation;

import com.google.common.base.Strings;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.data.TilePack;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;

import javax.inject.Inject;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** This file handles migrations between various versions of the plugin needed to keep user data valid with the latest code */
@Slf4j
public class TilePackMigrations {
    // The internal config group, used for stuff saved in the config that is not a plugin config.
    private static final String CONFIG_GROUP = "tilePacks";
    private static final String PACK_PREFIX = "pack_";
    private static final String CUSTOM_PACKS = "customPacks";
    private static final String TILE_PACK_CONFIGS = "tilePackConfigs";
    private static final String TILE_PACKS_VERSION = "tilePacksVersion";
    // The user facing config group, which is lowercase unlike the saved pack data group above.
    private static final String USER_CONFIG_GROUP = "tilepacks";
    private static final String OVERRIDE_OPACITY_ACTIVE = "overrideOpacityActive";
    private static final String OVERRIDE_OPACITY_MODE = "overrideOpacityMode";
    // More for reference than actual use.
    private static final int CURRENT_VERSION = 5;

    private final Gson gson;
    private final ConfigManager configManager;
    private final ChatMessageManager chatMessageManager;
    private final TilePacksConfig config;

    @Inject
    public TilePackMigrations(Gson gson, ConfigManager configManager,
                              ChatMessageManager chatMessageManager, TilePacksConfig config) {
        this.gson = gson;
        this.configManager = configManager;
        this.chatMessageManager = chatMessageManager;
        this.config = config;
    }

    public void migrateToLatest() {
        int version = loadVersion();

        if (version < 2) {
            migrateV1ToV2();
            saveVersion(2);
        }
        if (version < 3) {
            migrateV2toV3();
            saveVersion(3);
        }
        if (version < 4) {
            migrateV3ToV4();
            saveVersion(4);
        }
        if (version < 5) {
            migrateV4ToV5();
            saveVersion(5);
        }
    }

    private int loadVersion() {
        String version = configManager.getConfiguration(CONFIG_GROUP, TILE_PACKS_VERSION);
        return Strings.isNullOrEmpty(version) ? 1 : Integer.parseInt(version);
    }

    private void saveVersion(int version) {
        configManager.setConfiguration(CONFIG_GROUP, TILE_PACKS_VERSION, version);
    }

    private void migrateV1ToV2() {
        String customPacksJson = configManager.getConfiguration(CONFIG_GROUP, CUSTOM_PACKS);
        String tilePackConfigsJson = configManager.getConfiguration(CONFIG_GROUP, TILE_PACK_CONFIGS);

        if (Strings.isNullOrEmpty(customPacksJson) && Strings.isNullOrEmpty(tilePackConfigsJson)) {
            return;
        }

        Map<Integer, LegacyTilePack> customPacks = parseMap(customPacksJson,
                new TypeToken<Map<Integer, LegacyTilePack>>() { }.getType());
        Map<Integer, LegacyTilePackConfig> tilePackConfigs = parseMap(tilePackConfigsJson,
                new TypeToken<Map<Integer, LegacyTilePackConfig>>() { }.getType());

        Set<Integer> ids = new HashSet<>();
        ids.addAll(customPacks.keySet());
        ids.addAll(tilePackConfigs.keySet());

        for (Integer id : ids) {
            LegacyTilePack customPack = customPacks.get(id);
            LegacyTilePackConfig config = tilePackConfigs.get(id);
            boolean visible = config == null || config.visible;

            TilePack pack;
            if (customPack == null) {
                pack = new TilePack(id, visible);
            } else {
                pack = new TilePack(id, customPack.packName, customPack.link, customPack.packTiles);
                pack.visible = visible;
            }

            configManager.setConfiguration(CONFIG_GROUP, PACK_PREFIX + id, gson.toJson(pack));
        }

        verifySavedPacks(ids);

        configManager.unsetConfiguration(CONFIG_GROUP, CUSTOM_PACKS);
        configManager.unsetConfiguration(CONFIG_GROUP, TILE_PACK_CONFIGS);
    }

    private void verifySavedPacks(Set<Integer> ids) {
        for (Integer id : ids) {
            String json = configManager.getConfiguration(CONFIG_GROUP, PACK_PREFIX + id);
            if (Strings.isNullOrEmpty(json)) {
                throw new IllegalStateException("Saved tile pack config is missing for id " + id);
            }

            TilePack pack = gson.fromJson(json, TilePack.class);
            if (pack == null || !id.equals(pack.id)) {
                throw new IllegalStateException("Saved tile pack config is invalid for id " + id);
            }
        }
    }

    private <T> Map<Integer, T> parseMap(String json, Type type) {
        if (Strings.isNullOrEmpty(json)) {
            return new HashMap<>();
        }
        Map<Integer, T> parsed = gson.fromJson(json, type);
        return parsed == null ? new HashMap<>() : parsed;
    }

    private static class LegacyTilePack {
        private Integer id;
        private String packName;
        private String link;
        private String packTiles;
    }

    private static class LegacyTilePackConfig {
        private Integer packId;
        private boolean visible;
    }

    private void migrateV2toV3() {
        chatMessageManager.queue(QueuedMessage.builder()
                .type(ChatMessageType.CONSOLE)
                .runeLiteFormattedMessage("Tile packs now supports per pack edits. Click the pencil icon on an enabled pack to try it out.")
                .build());
        chatMessageManager.queue(QueuedMessage.builder()
                .type(ChatMessageType.CONSOLE)
                .runeLiteFormattedMessage("Tile packs new global tile opacity override now available. It's in the plugin config, not the main panel.")
                .build());
    }

    /**
     * The opacity override changed from the boolean overrideOpacityActive to the overrideOpacityMode list.
     * The new value is saved and read back before the old key is removed, so a failure leaves the old setting untouched.
     */
    private void migrateV3ToV4() {
        String legacyActive = configManager.getConfiguration(USER_CONFIG_GROUP, OVERRIDE_OPACITY_ACTIVE);
        if (Strings.isNullOrEmpty(legacyActive)) {
            return;
        }

        String mode = Boolean.parseBoolean(legacyActive) ? "ALL" : "OFF";
        configManager.setConfiguration(USER_CONFIG_GROUP, OVERRIDE_OPACITY_MODE, mode);

        String savedMode = configManager.getConfiguration(USER_CONFIG_GROUP, OVERRIDE_OPACITY_MODE);
        if (!mode.equals(savedMode)) {
            throw new IllegalStateException("Saved override opacity mode is invalid: " + savedMode);
        }

        configManager.unsetConfiguration(USER_CONFIG_GROUP, OVERRIDE_OPACITY_ACTIVE);
    }

    /**
     * Per pack settings used to follow the plugin config live until a pack was edited. Every saved full pack record
     * (custom packs and edited bundled packs) gets the current plugin defaults for the settings it does not have, so
     * changing the plugin defaults later does not change those packs. Settings a pack already has are kept, and
     * the light records of unedited bundled packs are left alone.
     * The new records are saved and read back, and the original records are restored if anything fails.
     */
    private void migrateV4ToV5() {
        String wholePrefix = ConfigManager.getWholeKey(CONFIG_GROUP, null, PACK_PREFIX);
        Map<String, String> originals = new LinkedHashMap<>();
        Map<String, TilePack> backfilled = new LinkedHashMap<>();

        for (String wholeKey : configManager.getConfigurationKeys(wholePrefix)) {
            String idText = wholeKey.substring(wholePrefix.length());
            String key = PACK_PREFIX + idText;
            try {
                Integer.valueOf(idText);
                String json = configManager.getConfiguration(CONFIG_GROUP, key);
                TilePack pack = gson.fromJson(json, TilePack.class);
                if (pack != null && pack.isFullRecord() && pack.fillMissingSettings(config)) {
                    originals.put(key, json);
                    backfilled.put(key, pack);
                }
            } catch (RuntimeException e) {
                // Unreadable records are ignored when packs load too, so there is nothing to backfill
                log.warn("Skipping unreadable tile pack config {} while backfilling settings", wholeKey, e);
            }
        }

        try {
            for (Map.Entry<String, TilePack> entry : backfilled.entrySet()) {
                configManager.setConfiguration(CONFIG_GROUP, entry.getKey(), gson.toJson(entry.getValue()));
            }
            verifyBackfilledPacks(backfilled);
        } catch (RuntimeException e) {
            restorePacks(originals);
            throw e;
        }
    }

    private void verifyBackfilledPacks(Map<String, TilePack> backfilled) {
        for (Map.Entry<String, TilePack> entry : backfilled.entrySet()) {
            String saved = configManager.getConfiguration(CONFIG_GROUP, entry.getKey());
            if (!gson.toJson(entry.getValue()).equals(saved)) {
                throw new IllegalStateException("Saved tile pack config is invalid for " + entry.getKey());
            }
        }
    }

    private void restorePacks(Map<String, String> originals) {
        for (Map.Entry<String, String> entry : originals.entrySet()) {
            try {
                configManager.setConfiguration(CONFIG_GROUP, entry.getKey(), entry.getValue());
            } catch (RuntimeException e) {
                log.error("Unable to restore tile pack config {}", entry.getKey(), e);
            }
        }
    }
}