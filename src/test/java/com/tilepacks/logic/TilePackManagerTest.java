package com.tilepacks.logic;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.TilePacksTest;
import com.tilepacks.data.GroundMarkerPoint;
import com.tilepacks.data.TilePack;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.Keybind;
import org.junit.Test;

import java.awt.Color;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TilePackManagerTest extends TilePacksTest {
    private final TilePacksConfig config = new TilePacksConfig() { };

    @Test
    public void customPackSaveUpdateAndDeleteUseIndividualKey() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        manager.addCustomPack("Custom", "[]");

        TilePack savedPack = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertEquals("Custom", savedPack.packName);
        assertTrue(savedPack.visible);
        assertEquals("10000", values.get("customId"));

        savedPack.visible = false;
        manager.updatePack(savedPack);
        assertFalse(gson.fromJson(values.get("pack_10000"), TilePack.class).visible);

        manager.removeCustomPack(10000);
        assertNull(values.get("pack_10000"));
    }

    @Test
    public void builtInVisibilitySavesWithoutReplacingResourcePack() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        TilePack resourcePack = manager.getTilePacks().get(1);
        String originalTiles = resourcePack.packTiles;
        String originalName = resourcePack.packName;
        String originalLink = resourcePack.link;
        resourcePack.visible = false;
        manager.updatePack(resourcePack);

        TilePack savedConfig = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), savedConfig.id);
        assertFalse(savedConfig.visible);
        assertNull(savedConfig.packName);
        assertNull(savedConfig.link);
        assertNull(savedConfig.packTiles);
        assertEquals(originalTiles, manager.getTilePacks().get(1).packTiles);

        TilePack preparedPack = manager.preparePackForEditing(1);
        TilePack fullOverride = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), fullOverride.id);
        assertEquals(originalName, fullOverride.packName);
        assertEquals(originalLink, fullOverride.link);
        assertEquals(originalTiles, fullOverride.packTiles);
        assertFalse(fullOverride.visible);
        assertEquals(originalTiles, preparedPack.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void prepareBundledPackCreatesSameIdFullCloneWithoutChangingEnabledPacks() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("packs", "[1,3]");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        TilePack bundledPack = manager.getTilePacks().get(1);
        TilePack preparedPack = manager.preparePackForEditing(1);
        TilePack savedOverride = gson.fromJson(values.get("pack_1"), TilePack.class);

        assertNotSame(bundledPack, preparedPack);
        assertEquals(bundledPack.id, preparedPack.id);
        assertEquals(bundledPack.packName, preparedPack.packName);
        assertEquals(bundledPack.link, preparedPack.link);
        assertEquals(bundledPack.packTiles, preparedPack.packTiles);
        assertSame(bundledPack.parsedPackTiles, preparedPack.parsedPackTiles);
        assertEquals(bundledPack.visible, preparedPack.visible);
        assertEquals(bundledPack.id, savedOverride.id);
        assertEquals(bundledPack.packName, savedOverride.packName);
        assertEquals(bundledPack.link, savedOverride.link);
        assertEquals(bundledPack.packTiles, savedOverride.packTiles);
        assertEquals(bundledPack.visible, savedOverride.visible);
        assertEquals("[1,3]", values.get("packs"));
        assertEquals(java.util.Arrays.asList(1, 3), manager.getEnabledPacks());
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void titleUpdateIsIdempotentAndReloadsAsFullOverride() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("packs", "[1,3]");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundledPack = manager.getTilePacks().get(1);

        manager.updatePackTitle(1, "Renamed pack");
        TilePack titledPack = manager.getTilePacks().get(1);
        assertSame(titledPack, manager.preparePackForEditing(1));
        assertEquals("Renamed pack", titledPack.packName);
        assertEquals(bundledPack.link, titledPack.link);
        assertEquals(bundledPack.packTiles, titledPack.packTiles);
        assertEquals("[1,3]", values.get("packs"));

        TilePackManager reloadedManager = new TilePackManager(gson, configManager, config);
        TilePack reloadedPack = reloadedManager.getTilePacks().get(1);
        assertEquals("Renamed pack", reloadedPack.packName);
        assertEquals(bundledPack.link, reloadedPack.link);
        assertEquals(bundledPack.packTiles, reloadedPack.packTiles);
        assertTrue(reloadedManager.getFullOverridePackIds().contains(1));

        reloadedPack.visible = false;
        reloadedManager.updatePack(reloadedPack);
        TilePack savedAfterUpdate = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals("Renamed pack", savedAfterUpdate.packName);
        assertEquals(bundledPack.link, savedAfterUpdate.link);
        assertEquals(bundledPack.packTiles, savedAfterUpdate.packTiles);
        assertFalse(savedAfterUpdate.visible);
        assertEquals("[1,3]", values.get("packs"));
    }

    @Test
    public void preparingCustomPackDoesNotAllocateIdOrLoseItsData() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("customId", "10005");
        values.put("packs", "[10005]");
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Custom\",\"link\":\"https://example.com\",\"packTiles\":\"[]\",\"visible\":false}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack customPack = manager.getTilePacks().get(10005);

        assertSame(customPack, manager.preparePackForEditing(10005));
        manager.updatePackTitle(10005, "Renamed custom");

        TilePack savedPack = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Integer.valueOf(10005), savedPack.id);
        assertEquals("Renamed custom", savedPack.packName);
        assertEquals("https://example.com", savedPack.link);
        assertEquals("[]", savedPack.packTiles);
        assertFalse(savedPack.visible);
        assertEquals("10005", values.get("customId"));
        assertEquals("[10005]", values.get("packs"));
        assertEquals(1, manager.getTilePacks().keySet().stream().filter(id -> id >= 10000).count());
    }

    @Test
    public void loadsSavedCustomPackFromIndividualKey() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10000", "{\"id\":10000,\"packName\":\"Saved\",\"packTiles\":\"[]\",\"visible\":false}");
        stubConfiguration(configManager, values);
        when(configManager.getConfigurationKeys(anyString()))
                .thenReturn(Collections.singletonList("tilePacks.pack_10000"));

        TilePack pack = new TilePackManager(gson, configManager, config).getTilePacks().get(10000);

        assertNotNull(pack);
        assertEquals("Saved", pack.packName);
        assertFalse(pack.visible);
    }

    @Test
    public void defaultColorIsSavedReloadedAndOldRecordsRemainNull() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).defaultColor);
        manager.updatePackDefaultColor(10005, new Color(12, 34, 56, 78));

        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(new Color(12, 34, 56, 78), saved.defaultColor);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(saved.defaultColor, reloaded.defaultColor);
    }

    @Test
    public void defaultColorUpdateDoesNotParseOrRewriteTileJson() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        String oldTileJson = "not-parsed-by-color-setting";
        values.put("pack_10005", gson.toJson(new TilePack(10005, "Legacy", oldTileJson)));
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        manager.updatePackDefaultColor(10005, Color.CYAN);

        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Color.CYAN, saved.defaultColor);
        assertEquals(oldTileJson, saved.packTiles);
    }

    @Test
    public void bundledDefaultColorUpdateCreatesFullSameIdOverrideAndFullUpdatesRetainIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);
        Color color = new Color(23, 45, 67, 89);

        manager.updatePackDefaultColor(1, color);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.link, override.link);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(color, override.defaultColor);
        override.visible = false;
        manager.updatePack(override);
        assertEquals(color, gson.fromJson(values.get("pack_1"), TilePack.class).defaultColor);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(color, reloaded.defaultColor);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void defaultColorAloneIdentifiesSavedBundledFullRecord() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack savedRecord = new TilePack();
        savedRecord.id = 1;
        savedRecord.visible = false;
        savedRecord.defaultColor = Color.GREEN;
        values.put("pack_1", gson.toJson(savedRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack loadedPack = manager.getTilePacks().get(1);

        assertNotNull(loadedPack.defaultColor);
        assertFalse(loadedPack.visible);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void fillOpacityIsSavedReloadedAndOldRecordsRemainNull() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).fillOpacity);
        manager.updatePackFillOpacity(10005, 120);

        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Integer.valueOf(120), saved.fillOpacity);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(Integer.valueOf(120), reloaded.fillOpacity);
    }

    @Test
    public void bundledFillOpacityUpdateCreatesFullSameIdOverrideAndFullUpdatesRetainIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);

        manager.updatePackFillOpacity(1, 0);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(Integer.valueOf(0), override.fillOpacity);
        override.visible = false;
        manager.updatePack(override);
        assertEquals(Integer.valueOf(0), gson.fromJson(values.get("pack_1"), TilePack.class).fillOpacity);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(Integer.valueOf(0), reloaded.fillOpacity);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void fillOpacityAloneIdentifiesSavedBundledFullRecord() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack savedRecord = new TilePack();
        savedRecord.id = 1;
        savedRecord.visible = false;
        savedRecord.fillOpacity = 80;
        values.put("pack_1", gson.toJson(savedRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack loadedPack = manager.getTilePacks().get(1);

        assertEquals(Integer.valueOf(80), loadedPack.fillOpacity);
        assertFalse(loadedPack.visible);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void borderWidthIsSavedReloadedAndOldRecordsRemainNull() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).borderWidth);
        manager.updatePackBorderWidth(10005, 3.5);

        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Double.valueOf(3.5), saved.borderWidth);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(Double.valueOf(3.5), reloaded.borderWidth);
    }

    @Test
    public void bundledBorderWidthUpdateCreatesFullSameIdOverrideAndFullUpdatesRetainIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);

        manager.updatePackBorderWidth(1, 0.0);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(Double.valueOf(0.0), override.borderWidth);
        override.visible = false;
        manager.updatePack(override);
        assertEquals(Double.valueOf(0.0), gson.fromJson(values.get("pack_1"), TilePack.class).borderWidth);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(Double.valueOf(0.0), reloaded.borderWidth);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void borderWidthAloneIdentifiesSavedBundledFullRecord() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack savedRecord = new TilePack();
        savedRecord.id = 1;
        savedRecord.visible = false;
        savedRecord.borderWidth = 4.0;
        values.put("pack_1", gson.toJson(savedRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack loadedPack = manager.getTilePacks().get(1);

        assertEquals(Double.valueOf(4.0), loadedPack.borderWidth);
        assertFalse(loadedPack.visible);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void overrideOpacityIsSavedReloadedAndOldRecordsRemainNull() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).overrideOpacity);
        manager.updatePackOverrideOpacity(10005, 40);

        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Integer.valueOf(40), saved.overrideOpacity);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(Integer.valueOf(40), reloaded.overrideOpacity);
    }

    @Test
    public void overrideOpacityModeIsSavedReloadedAndOffIsNotTheSameAsNotCustomized() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).overrideOpacityMode);
        manager.updatePackOverrideOpacityMode(10005, OverrideOpacityMode.OFF);

        assertTrue(values.get("pack_10005").contains("\"overrideOpacityMode\":\"OFF\""));
        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(OverrideOpacityMode.OFF, saved.overrideOpacityMode);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(OverrideOpacityMode.OFF, reloaded.overrideOpacityMode);
    }

    @Test
    public void bundledOverrideOpacitySettingsCreateFullSameIdOverrideAndFullUpdatesRetainThem() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);

        manager.updatePackOverrideOpacity(1, 0);
        manager.updatePackOverrideOpacityMode(1, OverrideOpacityMode.CAP);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(Integer.valueOf(0), override.overrideOpacity);
        assertEquals(OverrideOpacityMode.CAP, override.overrideOpacityMode);
        override.visible = false;
        manager.updatePack(override);
        TilePack afterUpdate = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(0), afterUpdate.overrideOpacity);
        assertEquals(OverrideOpacityMode.CAP, afterUpdate.overrideOpacityMode);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(Integer.valueOf(0), reloaded.overrideOpacity);
        assertEquals(OverrideOpacityMode.CAP, reloaded.overrideOpacityMode);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void overrideOpacitySettingsEachIdentifySavedBundledFullRecords() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack opacityRecord = new TilePack();
        opacityRecord.id = 1;
        opacityRecord.overrideOpacity = 60;
        values.put("pack_1", gson.toJson(opacityRecord));
        TilePack modeRecord = new TilePack();
        modeRecord.id = 2;
        modeRecord.overrideOpacityMode = OverrideOpacityMode.ALL;
        values.put("pack_2", gson.toJson(modeRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertEquals(Integer.valueOf(60), manager.getTilePacks().get(1).overrideOpacity);
        assertEquals(OverrideOpacityMode.ALL, manager.getTilePacks().get(2).overrideOpacityMode);
        assertTrue(manager.getFullOverridePackIds().contains(1));
        assertTrue(manager.getFullOverridePackIds().contains(2));
    }

    @Test
    public void overrideColorActiveIsSavedReloadedAndFalseIsNotTheSameAsNotCustomized() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).overrideColorActive);
        manager.updatePackOverrideColorActive(10005, false);

        assertTrue(values.get("pack_10005").contains("\"overrideColorActive\":false"));
        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Boolean.FALSE, saved.overrideColorActive);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(Boolean.FALSE, reloaded.overrideColorActive);
    }

    @Test
    public void bundledOverrideColorActiveUpdateCreatesFullSameIdOverrideAndFullUpdatesRetainIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);

        manager.updatePackOverrideColorActive(1, true);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(Boolean.TRUE, override.overrideColorActive);
        override.visible = false;
        manager.updatePack(override);
        assertEquals(Boolean.TRUE, gson.fromJson(values.get("pack_1"), TilePack.class).overrideColorActive);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(Boolean.TRUE, reloaded.overrideColorActive);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void overrideColorActiveAloneIdentifiesSavedBundledFullRecord() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack savedRecord = new TilePack();
        savedRecord.id = 1;
        savedRecord.visible = false;
        savedRecord.overrideColorActive = true;
        values.put("pack_1", gson.toJson(savedRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack loadedPack = manager.getTilePacks().get(1);

        assertEquals(Boolean.TRUE, loadedPack.overrideColorActive);
        assertFalse(loadedPack.visible);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void showLabelsAndDrawTilesOnMinimapAreSavedReloadedAndFalseIsNotTheSameAsNotCustomized() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertNull(manager.getTilePacks().get(10005).showLabels);
        assertNull(manager.getTilePacks().get(10005).drawTilesOnMinimap);
        manager.updatePackShowLabels(10005, false);
        manager.updatePackDrawTilesOnMinimap(10005, true);

        assertTrue(values.get("pack_10005").contains("\"showLabels\":false"));
        assertTrue(values.get("pack_10005").contains("\"drawTilesOnMinimap\":true"));
        TilePack saved = gson.fromJson(values.get("pack_10005"), TilePack.class);
        assertEquals(Boolean.FALSE, saved.showLabels);
        assertEquals(Boolean.TRUE, saved.drawTilesOnMinimap);
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);
        assertEquals(Boolean.FALSE, reloaded.showLabels);
        assertEquals(Boolean.TRUE, reloaded.drawTilesOnMinimap);
    }

    @Test
    public void bundledShowLabelsAndDrawTilesOnMinimapCreateFullSameIdOverrideAndFullUpdatesRetainThem() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);

        manager.updatePackShowLabels(1, false);
        manager.updatePackDrawTilesOnMinimap(1, true);

        TilePack override = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Integer.valueOf(1), override.id);
        assertEquals(bundled.packName, override.packName);
        assertEquals(bundled.packTiles, override.packTiles);
        assertEquals(Boolean.FALSE, override.showLabels);
        assertEquals(Boolean.TRUE, override.drawTilesOnMinimap);
        override.visible = false;
        manager.updatePack(override);
        TilePack afterUpdate = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(Boolean.FALSE, afterUpdate.showLabels);
        assertEquals(Boolean.TRUE, afterUpdate.drawTilesOnMinimap);

        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(Boolean.FALSE, reloaded.showLabels);
        assertEquals(Boolean.TRUE, reloaded.drawTilesOnMinimap);
        assertEquals(bundled.packTiles, reloaded.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
    }

    @Test
    public void showLabelsAndDrawTilesOnMinimapEachIdentifySavedBundledFullRecords() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        TilePack labelsRecord = new TilePack();
        labelsRecord.id = 1;
        labelsRecord.showLabels = false;
        values.put("pack_1", gson.toJson(labelsRecord));
        TilePack minimapRecord = new TilePack();
        minimapRecord.id = 2;
        minimapRecord.drawTilesOnMinimap = true;
        values.put("pack_2", gson.toJson(minimapRecord));
        stubConfiguration(configManager, values);

        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertEquals(Boolean.FALSE, manager.getTilePacks().get(1).showLabels);
        assertEquals(Boolean.TRUE, manager.getTilePacks().get(2).drawTilesOnMinimap);
        assertTrue(manager.getFullOverridePackIds().contains(1));
        assertTrue(manager.getFullOverridePackIds().contains(2));
    }

    @Test
    public void openingACustomPackForEditingSavesTheCurrentConfigDefaultsIntoIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, customConfig());

        TilePack prepared = manager.preparePackForEditing(10005);

        assertCustomConfigDefaults(prepared);
        assertCustomConfigDefaults(gson.fromJson(values.get("pack_10005"), TilePack.class));
    }

    @Test
    public void openingABundledPackForEditingSavesTheCurrentConfigDefaultsIntoTheOverride() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, customConfig());

        TilePack prepared = manager.preparePackForEditing(1);

        assertCustomConfigDefaults(prepared);
        assertCustomConfigDefaults(gson.fromJson(values.get("pack_1"), TilePack.class));
    }

    @Test
    public void changingTheConfigDefaultsLaterDoesNotChangeAnOpenedPack() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\"}");
        stubConfiguration(configManager, values);
        new TilePackManager(gson, configManager, customConfig()).preparePackForEditing(10005);

        // A later session where the plugin defaults are different
        TilePackManager reloaded = new TilePackManager(gson, configManager, config);
        TilePack pack = reloaded.preparePackForEditing(10005);

        assertCustomConfigDefaults(pack);
        assertCustomConfigDefaults(reloaded.getTilePacks().get(10005));
    }

    @Test
    public void newCustomPacksStartWithTheCurrentConfigDefaults() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, customConfig());

        Integer packId = manager.addCustomPack("New", "[]");

        assertCustomConfigDefaults(manager.getTilePacks().get(packId));
        assertCustomConfigDefaults(gson.fromJson(values.get("pack_" + packId), TilePack.class));
    }

    @Test
    public void openingAPackKeepsTheSettingsItAlreadyHas() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005",
                "{\"id\":10005,\"packName\":\"Legacy\",\"packTiles\":\"[]\",\"fillOpacity\":7,\"showLabels\":true}");
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, customConfig());

        TilePack prepared = manager.preparePackForEditing(10005);

        assertEquals(Integer.valueOf(7), prepared.fillOpacity);
        assertEquals(Boolean.TRUE, prepared.showLabels);
        assertEquals(Double.valueOf(4.5), prepared.borderWidth);
        assertEquals(Color.MAGENTA, prepared.defaultColor);
        assertEquals(Integer.valueOf(7), gson.fromJson(values.get("pack_10005"), TilePack.class).fillOpacity);
    }

    @Test
    public void openingAPackThatHasEverySettingDoesNotSaveItAgain() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        Integer packId = manager.addCustomPack("Complete", "[]");
        String saved = values.get("pack_" + packId);

        manager.preparePackForEditing(packId);
        values.put("pack_" + packId, saved + " ");
        manager.preparePackForEditing(packId);

        // The marker space is only still there if the second prepare did not write the pack again
        assertEquals(saved + " ", values.get("pack_" + packId));
    }

    @Test
    public void configDefaultsOutsideTheValidRangeAreClampedWhenSaved() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePacksConfig outOfRange = new TilePacksConfig() {
            @Override
            public int fillOpacity() {
                return 999;
            }

            @Override
            public double borderWidth() {
                return 99;
            }

            @Override
            public int overrideOpacity() {
                return 500;
            }
        };
        TilePackManager manager = new TilePackManager(gson, configManager, outOfRange);

        TilePack created = manager.getTilePacks().get(manager.addCustomPack("Clamped", "[]"));

        assertEquals(Integer.valueOf(255), created.fillOpacity);
        assertEquals(Double.valueOf(10.0), created.borderWidth);
        assertEquals(Integer.valueOf(100), created.overrideOpacity);
    }

    @Test
    public void creatingEmptyPackStoresEmptyArrayAndEnablesIt() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        manager.addCustomPack("Empty", "[]");

        TilePack saved = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertEquals("[]", saved.packTiles);
        assertEquals(java.util.Collections.singletonList(10000), manager.getEnabledPacks());
        assertTrue(manager.isPackEnabled(10000));
        assertEquals("10000", values.get("customId"));
    }

    @Test
    public void bundledPacksAreLoadedWithParsedTiles() {
        ConfigManager configManager = mockConfigManager();
        stubConfiguration(configManager, new HashMap<>());
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        for (TilePack pack : manager.getTilePacks().values()) {
            assertNotNull("Pack " + pack.id + " has unparsed tiles", pack.parsedPackTiles);
        }
        TilePack abyssalSire = manager.getTilePacks().get(1);
        assertEquals(24, abyssalSire.parsedPackTiles.size());
        assertEquals(11850, abyssalSire.parsedPackTiles.get(0).getRegionId());
    }

    @Test
    public void parseTilesDropsNullEntriesAndRejectsUnreadableJson() {
        ConfigManager configManager = mockConfigManager();
        stubConfiguration(configManager, new HashMap<>());
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        List<GroundMarkerPoint> parsed = manager.parseTiles(
                "[null,{\"regionId\":1,\"regionX\":2,\"regionY\":3,\"z\":0}]");

        assertEquals(1, parsed.size());
        assertEquals(2, parsed.get(0).getRegionX());
        assertEquals(Collections.emptyList(), manager.parseTiles("[]"));
        assertNull(manager.parseTiles("not json"));
        assertNull(manager.parseTiles("null"));
        assertNull(manager.parseTiles(null));
    }

    @Test
    public void customPackIsCreatedWithParsedTiles() {
        ConfigManager configManager = mockConfigManager();
        stubConfiguration(configManager, new HashMap<>());
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        String tilesJson = gson.toJson(Arrays.asList(point(0, "first"), point(1, null)));

        Integer packId = manager.addCustomPack("Custom", tilesJson);

        TilePack pack = manager.getTilePacks().get(packId);
        assertEquals(tilesJson, pack.packTiles);
        assertEquals(2, pack.parsedPackTiles.size());
        assertEquals("first", pack.parsedPackTiles.get(0).getLabel());
        assertEquals(Color.RED, pack.parsedPackTiles.get(0).getColor());
    }

    @Test
    public void savedPackIsLoadedWithParsedTiles() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10000", gson.toJson(new TilePack(10000, "Saved",
                gson.toJson(Arrays.asList(point(0, "first"), point(1, null), point(2, null))))));
        stubConfiguration(configManager, values);

        TilePack pack = new TilePackManager(gson, configManager, config).getTilePacks().get(10000);

        assertEquals(3, pack.parsedPackTiles.size());
        assertEquals("first", pack.parsedPackTiles.get(0).getLabel());
    }

    @Test
    public void unreadableSavedTilesLeaveParsedTilesNull() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        values.put("pack_10005", gson.toJson(new TilePack(10005, "Broken", "not json")));
        stubConfiguration(configManager, values);

        TilePack pack = new TilePackManager(gson, configManager, config).getTilePacks().get(10005);

        assertEquals("not json", pack.packTiles);
        assertNull(pack.parsedPackTiles);
    }

    @Test
    public void parsedTilesAreNotSerializedIntoTheSavedPack() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        manager.addCustomPack("Custom", gson.toJson(Arrays.asList(point(0, null))));
        assertFalse(values.get("pack_10000").contains("parsedPackTiles"));

        manager.updatePackTiles(10000, Arrays.asList(point(1, null)));
        assertFalse(values.get("pack_10000").contains("parsedPackTiles"));
    }

    @Test
    public void updatePackTilesKeepsPackStringAndParsedListInSync() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        manager.addCustomPack("Tiles", "[]");
        List<GroundMarkerPoint> points = new ArrayList<>(Arrays.asList(point(0, "first"), point(1, null)));

        manager.updatePackTiles(10000, points);
        points.add(point(2, null));

        TilePack pack = manager.getTilePacks().get(10000);
        assertEquals(2, pack.parsedPackTiles.size());
        assertEquals("first", pack.parsedPackTiles.get(0).getLabel());
        TilePack saved = gson.fromJson(values.get("pack_10000"), TilePack.class);
        assertEquals(pack.packTiles, saved.packTiles);
        assertEquals(pack.parsedPackTiles, manager.parseTiles(saved.packTiles));
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(10000);
        assertEquals(pack.parsedPackTiles, reloaded.parsedPackTiles);
        assertEquals("first", reloaded.parsedPackTiles.get(0).getLabel());
    }

    @Test
    public void updatePackTilesOnBundledPackCreatesOverrideWithParsedTiles() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        TilePack bundled = manager.getTilePacks().get(1);
        String bundledName = bundled.packName;

        manager.updatePackTiles(1, Arrays.asList(point(5, "only")));

        TilePack updated = manager.getTilePacks().get(1);
        assertEquals(1, updated.parsedPackTiles.size());
        assertEquals("only", updated.parsedPackTiles.get(0).getLabel());
        TilePack saved = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertEquals(bundledName, saved.packName);
        assertEquals(updated.packTiles, saved.packTiles);
        assertTrue(manager.getFullOverridePackIds().contains(1));
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(updated.parsedPackTiles, reloaded.parsedPackTiles);
    }

    @Test
    public void bundledPackHotkeySavesAsLightRecordAndReloads() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        String originalTiles = manager.getTilePacks().get(1).packTiles;

        manager.updatePackHotkey(1, new Keybind(KeyEvent.VK_F1, InputEvent.CTRL_DOWN_MASK));

        TilePack saved = gson.fromJson(values.get("pack_1"), TilePack.class);
        assertNull(saved.packName);
        assertEquals(KeyEvent.VK_F1, saved.hotkey.getKeyCode());
        assertFalse(manager.getFullOverridePackIds().contains(1));
        TilePack reloaded = new TilePackManager(gson, configManager, config).getTilePacks().get(1);
        assertEquals(KeyEvent.VK_F1, reloaded.hotkey.getKeyCode());
        assertEquals(originalTiles, reloaded.packTiles);

        manager.updatePackHotkey(1, null);
        assertNull(new TilePackManager(gson, configManager, config).getTilePacks().get(1).hotkey);
    }

    @Test
    public void hotkeySurvivesPreparingForEditing() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);
        manager.updatePackHotkey(1, new Keybind(KeyEvent.VK_F2, 0));

        TilePack prepared = manager.preparePackForEditing(1);

        assertEquals(KeyEvent.VK_F2, prepared.hotkey.getKeyCode());
        assertEquals(KeyEvent.VK_F2, gson.fromJson(values.get("pack_1"), TilePack.class).hotkey.getKeyCode());
    }

    @Test
    public void dismissedEditTipStaysDismissed() {
        ConfigManager configManager = mockConfigManager();
        Map<String, String> values = new HashMap<>();
        stubConfiguration(configManager, values);
        TilePackManager manager = new TilePackManager(gson, configManager, config);

        assertFalse(manager.isEditTipDismissed());
        manager.dismissEditTip();

        assertTrue(manager.isEditTipDismissed());
        assertTrue(new TilePackManager(gson, configManager, config).isEditTipDismissed());
    }

    private static GroundMarkerPoint point(int regionX, String label) {
        return new GroundMarkerPoint(12850, regionX, 29, 2, Color.RED, label);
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
                    java.util.List<String> keys = new java.util.ArrayList<>();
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