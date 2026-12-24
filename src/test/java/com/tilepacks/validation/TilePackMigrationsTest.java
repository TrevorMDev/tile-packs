package com.tilepacks.validation;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.TilePacksTest;
import com.tilepacks.data.TilePack;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.config.ConfigManager;
import org.junit.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class TilePackMigrationsTest extends TilePacksTest {
    private static final String CUSTOM_PACK_JSON =
            "{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\",\"visible\":false}";

    private final TilePacksConfig config = new TilePacksConfig() { };

    @Test
    public void migratesCustomPacksAndBuiltInConfigs() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("customPacks", "{\"10000\":{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\"}}");
        values.put("tilePackConfigs", "{\"10000\":{\"packId\":10000,\"visible\":false},\"42\":{\"packId\":42,\"visible\":false}}");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        TilePack customPack = gson.fromJson(values.get("pack_10000"), TilePack.class);
        TilePack builtInConfig = gson.fromJson(values.get("pack_42"), TilePack.class);
        assertEquals("Custom", customPack.packName);
        assertFalse(customPack.visible);
        assertEquals(Integer.valueOf(42), builtInConfig.id);
        assertFalse(builtInConfig.visible);
        assertNull(values.get("customPacks"));
        assertNull(values.get("tilePackConfigs"));
    }

    @Test
    public void missingLegacyVisibilityDefaultsToVisible() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("customPacks", "{\"10000\":{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\"}}");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        TilePack pack = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertTrue(pack.visible);
    }

    @Test
    public void alreadyMigratedConfigurationIsNotChanged() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "5");
        values.put("pack_10000", "{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\",\"visible\":true}");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        assertEquals("Custom", gson.fromJson(values.get("pack_10000"), TilePack.class).packName);
        verify(configManager, never()).setConfiguration(anyString(), anyString(), any());
    }

    @Test(expected = RuntimeException.class)
    public void malformedLegacyConfigurationKeepsOldValues() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("customPacks", "not json");
        stubConfiguration(configManager, values);

        try {
            migrate(configManager, config);
        } finally {
            assertEquals("not json", values.get("customPacks"));
            assertNull(values.get("tilePacksVersion"));
        }
    }

    @Test(expected = IllegalStateException.class)
    public void failedReadBackKeepsOldValues() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("customPacks", "{\"10000\":{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\"}}");
        stubConfiguration(configManager, values);
        doAnswer(invocation -> null)
                .when(configManager).setConfiguration(anyString(), anyString(), any());

        try {
            migrate(configManager, config);
        } finally {
            assertNotNull(values.get("customPacks"));
            assertNull(values.get("tilePacksVersion"));
        }
    }

    @Test
    public void migratesActiveOverrideOpacityToAll() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "3");
        values.put("overrideOpacityActive", "true");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        assertEquals("ALL", values.get("overrideOpacityMode"));
        assertNull(values.get("overrideOpacityActive"));
        assertEquals("5", values.get("tilePacksVersion"));
    }

    @Test
    public void migratesInactiveOverrideOpacityToOff() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "3");
        values.put("overrideOpacityActive", "false");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        assertEquals("OFF", values.get("overrideOpacityMode"));
        assertNull(values.get("overrideOpacityActive"));
        assertEquals("5", values.get("tilePacksVersion"));
    }

    @Test
    public void missingOverrideOpacityActiveWritesNoMode() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "3");
        stubConfiguration(configManager, values);

        migrate(configManager, config);

        assertNull(values.get("overrideOpacityMode"));
        assertEquals("5", values.get("tilePacksVersion"));
    }

    @Test(expected = IllegalStateException.class)
    public void failedOverrideOpacityReadBackKeepsOldValue() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "3");
        values.put("overrideOpacityActive", "true");
        stubConfiguration(configManager, values);
        doAnswer(invocation -> null)
                .when(configManager).setConfiguration(anyString(), anyString(), any());

        try {
            migrate(configManager, config);
        } finally {
            assertEquals("true", values.get("overrideOpacityActive"));
            assertNull(values.get("overrideOpacityMode"));
            assertEquals("3", values.get("tilePacksVersion"));
        }
    }

    @Test
    public void backfillsCustomPacksWithTheCurrentConfigDefaults() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "4");
        values.put("pack_10000", CUSTOM_PACK_JSON);
        stubConfiguration(configManager, values);

        migrate(configManager, customConfig());

        TilePack pack = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertEquals("Custom", pack.packName);
        assertEquals("[]", pack.packTiles);
        assertFalse(pack.visible);
        assertCustomConfigDefaults(pack);
        assertEquals("5", values.get("tilePacksVersion"));
    }

    @Test
    public void backfillKeepsSettingsThePackAlreadyHas() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "4");
        values.put("pack_10000",
                "{\"id\":10000,\"packName\":\"Custom\",\"packTiles\":\"[]\",\"fillOpacity\":7,\"showLabels\":true}");
        stubConfiguration(configManager, values);

        migrate(configManager, customConfig());

        TilePack pack = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertEquals(Integer.valueOf(7), pack.fillOpacity);
        assertEquals(Boolean.TRUE, pack.showLabels);
        assertEquals(Double.valueOf(4.5), pack.borderWidth);
        assertEquals(Color.MAGENTA, pack.defaultColor);
    }

    @Test
    public void backfillCoversEditedBundledPacksButNotLightRecords() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        String lightRecord = "{\"id\":1,\"visible\":false}";
        values.put("tilePacksVersion", "4");
        values.put("pack_1", lightRecord);
        values.put("pack_2", "{\"id\":2,\"packName\":\"Renamed\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);

        migrate(configManager, customConfig());

        assertEquals(lightRecord, values.get("pack_1"));
        TilePack editedBundled = gson.fromJson(values.get("pack_2"), TilePack.class);
        assertEquals("Renamed", editedBundled.packName);
        assertCustomConfigDefaults(editedBundled);
    }

    @Test
    public void backfillSkipsUnreadableRecordsAndStillFinishes() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "4");
        values.put("pack_10000", CUSTOM_PACK_JSON);
        values.put("pack_10001", "not json");
        stubConfiguration(configManager, values);

        migrate(configManager, customConfig());

        assertEquals("not json", values.get("pack_10001"));
        assertCustomConfigDefaults(gson.fromJson(values.get("pack_10000"), TilePack.class));
        assertEquals("5", values.get("tilePacksVersion"));
    }

    @Test
    public void backfilledPacksAreNotChangedAgain() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "4");
        values.put("pack_10000", CUSTOM_PACK_JSON);
        stubConfiguration(configManager, values);
        migrate(configManager, customConfig());
        String backfilled = values.get("pack_10000");

        values.put("tilePacksVersion", "4");
        migrate(configManager, config);

        assertEquals(backfilled, values.get("pack_10000"));
    }

    @Test(expected = IllegalStateException.class)
    public void failedBackfillReadBackKeepsOldValues() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("tilePacksVersion", "4");
        values.put("pack_10000", CUSTOM_PACK_JSON);
        stubConfiguration(configManager, values);
        doAnswer(invocation -> null)
                .when(configManager).setConfiguration(anyString(), anyString(), any());

        try {
            migrate(configManager, customConfig());
        } finally {
            assertEquals(CUSTOM_PACK_JSON, values.get("pack_10000"));
            assertEquals("4", values.get("tilePacksVersion"));
        }
    }

    @Test
    public void partiallyFailedBackfillRestoresPacksAlreadyWritten() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        String secondPack = "{\"id\":10001,\"packName\":\"Second\",\"packTiles\":\"[]\"}";
        values.put("tilePacksVersion", "4");
        values.put("pack_10000", CUSTOM_PACK_JSON);
        values.put("pack_10001", secondPack);
        stubConfiguration(configManager, values);
        // Writes to the second pack are silently lost, so its read back fails after the first pack was written
        doAnswer(invocation -> {
            String key = invocation.getArgument(1, String.class);
            if (!"pack_10001".equals(key)) {
                values.put(key, invocation.getArgument(2, String.class));
            }
            return null;
        }).when(configManager).setConfiguration(anyString(), anyString(), anyString());

        try {
            migrate(configManager, customConfig());
            throw new AssertionError("Expected the migration to fail");
        } catch (IllegalStateException expected) {
            assertEquals(CUSTOM_PACK_JSON, values.get("pack_10000"));
            assertEquals(secondPack, values.get("pack_10001"));
            assertEquals("4", values.get("tilePacksVersion"));
        }
    }

    private void migrate(ConfigManager configManager, TilePacksConfig packConfig) {
        new TilePackMigrations(gson, configManager, mock(ChatMessageManager.class), packConfig).migrateToLatest();
    }

    private static TilePacksConfig customConfig() {
        return new TilePacksConfig() {
            @Override
            public Color overrideColor() {
                return Color.MAGENTA;
            }

            @Override
            public boolean overrideColorActive() {
                return true;
            }

            @Override
            public int fillOpacity() {
                return 120;
            }

            @Override
            public double borderWidth() {
                return 4.5;
            }

            @Override
            public int overrideOpacity() {
                return 30;
            }

            @Override
            public OverrideOpacityMode overrideOpacityMode() {
                return OverrideOpacityMode.CAP;
            }

            @Override
            public boolean drawTilesOnMinimmap() {
                return true;
            }

            @Override
            public boolean showLabels() {
                return false;
            }
        };
    }

    private static void assertCustomConfigDefaults(TilePack pack) {
        assertEquals(Color.MAGENTA, pack.defaultColor);
        assertEquals(Boolean.TRUE, pack.overrideColorActive);
        assertEquals(Integer.valueOf(120), pack.fillOpacity);
        assertEquals(Double.valueOf(4.5), pack.borderWidth);
        assertEquals(Integer.valueOf(30), pack.overrideOpacity);
        assertEquals(OverrideOpacityMode.CAP, pack.overrideOpacityMode);
        assertEquals(Boolean.TRUE, pack.drawTilesOnMinimap);
        assertEquals(Boolean.FALSE, pack.showLabels);
    }

    private ConfigManager mockConfigManager() {
        return mock(ConfigManager.class);
    }

    private void stubConfiguration(ConfigManager configManager, Map<String, String> values) {
        when(configManager.getConfiguration(anyString(), anyString()))
                .thenAnswer(invocation -> values.get(invocation.getArgument(1)));
        when(configManager.getConfigurationKeys(anyString()))
                .thenAnswer(invocation -> {
                    List<String> keys = new ArrayList<>();
                    for (String key : values.keySet()) {
                        if (key.startsWith("pack_")) {
                            keys.add("tilePacks." + key);
                        }
                    }
                    return keys;
                });
        doAnswer(invocation -> {
            String key = invocation.getArgument(1, String.class);
            values.put(key, invocation.getArgument(2, String.class));
            return null;
        }).when(configManager).setConfiguration(anyString(), anyString(), anyString());
        doAnswer(invocation -> {
            String key = invocation.getArgument(1, String.class);
            values.put(key, String.valueOf(invocation.getArgument(2, Integer.class)));
            return null;
        }).when(configManager).setConfiguration(anyString(), anyString(), anyInt());
        doAnswer(invocation -> {
            values.remove(invocation.getArgument(1, String.class));
            return null;
        }).when(configManager).unsetConfiguration(anyString(), anyString());
    }
}