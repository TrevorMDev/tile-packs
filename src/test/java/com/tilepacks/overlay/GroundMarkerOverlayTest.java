package com.tilepacks.overlay;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.TilePacksTest;
import com.tilepacks.data.GroundMarkerPoint;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class GroundMarkerOverlayTest extends TilePacksTest {
    private static final Color OPAQUE = new Color(10, 20, 30, 255);
    private static final Color FAINT = new Color(10, 20, 30, 40);
    private static final Color TILE = new Color(1, 2, 3);
    private static final Color PACK = new Color(4, 5, 6);
    private static final Color CONFIG = new Color(7, 8, 9);

    @Test
    public void offLeavesTheColorUntouched() {
        assertSame(OPAQUE, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.OFF, 10));
        assertSame(FAINT, GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.OFF, 10));
    }

    @Test
    public void allSetsTheAlphaToTheOverrideForOpaqueAndFaintTiles() {
        assertEquals(128, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.ALL, 50).getAlpha());
        assertEquals(128, GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.ALL, 50).getAlpha());
    }

    @Test
    public void allKeepsTheRgb() {
        Color result = GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.ALL, 50);

        assertEquals(10, result.getRed());
        assertEquals(20, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    @Test
    public void capLowersTilesAboveTheCap() {
        Color result = GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.CAP, 50);

        assertEquals(128, result.getAlpha());
    }

    @Test
    public void capDoesNotRaiseTilesBelowTheCap() {
        Color result = GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.CAP, 50);

        assertEquals(FAINT, result);
    }

    @Test
    public void capLeavesTilesExactlyAtTheCapUnchanged() {
        Color atCap = new Color(10, 20, 30, 128);

        Color result = GroundMarkerOverlay.applyOverrideOpacity(atCap, OverrideOpacityMode.CAP, 50);

        assertEquals(atCap, result);
    }

    @Test
    public void capKeepsTheRgb() {
        Color result = GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.CAP, 50);

        assertEquals(10, result.getRed());
        assertEquals(20, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    @Test
    public void capAtZeroHidesEveryTile() {
        assertEquals(0, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.CAP, 0).getAlpha());
        assertEquals(0, GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.CAP, 0).getAlpha());
    }

    @Test
    public void capAtFullOpacityChangesNothing() {
        assertEquals(OPAQUE, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.CAP, 100));
        assertEquals(FAINT, GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.CAP, 100));
    }

    @Test
    public void overridePercentIsConvertedToAlphaWithRounding() {
        assertEquals(64, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.ALL, 25).getAlpha());
        assertEquals(128, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.ALL, 50).getAlpha());
        assertEquals(255, GroundMarkerOverlay.applyOverrideOpacity(FAINT, OverrideOpacityMode.ALL, 100).getAlpha());
    }

    @Test
    public void fillOpacityUsesTheConfigDefaultWhenThePackHasNone() {
        assertEquals(50, GroundMarkerOverlay.resolveFillOpacity(null, config(OverrideOpacityMode.OFF, 100)));
    }

    @Test
    public void fillOpacityUsesThePackValueWhenCustomized() {
        assertEquals(200, GroundMarkerOverlay.resolveFillOpacity(200, config(OverrideOpacityMode.OFF, 100)));
    }

    @Test
    public void fillOpacityOfZeroIsACustomizedValueNotAMissingOne() {
        assertEquals(0, GroundMarkerOverlay.resolveFillOpacity(0, config(OverrideOpacityMode.OFF, 100)));
    }

    @Test
    public void fillOpacityIsClampedToTheValidAlphaRange() {
        TilePacksConfig outOfRange = new TilePacksConfig() {
            @Override
            public int fillOpacity() {
                return 999;
            }
        };

        assertEquals(255, GroundMarkerOverlay.resolveFillOpacity(null, outOfRange));
        assertEquals(255, GroundMarkerOverlay.resolveFillOpacity(300, config(OverrideOpacityMode.OFF, 100)));
        assertEquals(0, GroundMarkerOverlay.resolveFillOpacity(-5, config(OverrideOpacityMode.OFF, 100)));
    }

    @Test
    public void borderWidthUsesTheConfigDefaultWhenThePackHasNone() {
        assertEquals(2.0, GroundMarkerOverlay.resolveBorderWidth(null, config(OverrideOpacityMode.OFF, 100)), 0.0);
    }

    @Test
    public void borderWidthUsesThePackValueWhenCustomized() {
        assertEquals(5.5, GroundMarkerOverlay.resolveBorderWidth(5.5, config(OverrideOpacityMode.OFF, 100)), 0.0);
    }

    @Test
    public void borderWidthOfZeroIsACustomizedValueNotAMissingOne() {
        assertEquals(0.0, GroundMarkerOverlay.resolveBorderWidth(0.0, config(OverrideOpacityMode.OFF, 100)), 0.0);
    }

    @Test
    public void borderWidthIsClampedToTheRangeTheEditorAllows() {
        TilePacksConfig outOfRange = new TilePacksConfig() {
            @Override
            public double borderWidth() {
                return 50;
            }
        };

        assertEquals(10.0, GroundMarkerOverlay.resolveBorderWidth(null, outOfRange), 0.0);
        assertEquals(10.0, GroundMarkerOverlay.resolveBorderWidth(25.0, config(OverrideOpacityMode.OFF, 100)), 0.0);
        assertEquals(0.0, GroundMarkerOverlay.resolveBorderWidth(-1.0, config(OverrideOpacityMode.OFF, 100)), 0.0);
    }

    @Test
    public void overrideOpacityUsesTheConfigDefaultWhenThePackHasNone() {
        assertEquals(30, GroundMarkerOverlay.resolveOverrideOpacity(null, config(OverrideOpacityMode.ALL, 30)));
    }

    @Test
    public void overrideOpacityUsesThePackValueWhenCustomized() {
        assertEquals(80, GroundMarkerOverlay.resolveOverrideOpacity(80, config(OverrideOpacityMode.ALL, 30)));
    }

    @Test
    public void overrideOpacityOfZeroIsACustomizedValueNotAMissingOne() {
        assertEquals(0, GroundMarkerOverlay.resolveOverrideOpacity(0, config(OverrideOpacityMode.ALL, 30)));
    }

    @Test
    public void overrideOpacityIsClampedSoTheAlphaIsAlwaysValid() {
        assertEquals(100, GroundMarkerOverlay.resolveOverrideOpacity(250, config(OverrideOpacityMode.ALL, 30)));
        assertEquals(100, GroundMarkerOverlay.resolveOverrideOpacity(null, config(OverrideOpacityMode.ALL, 500)));
        assertEquals(0, GroundMarkerOverlay.resolveOverrideOpacity(-3, config(OverrideOpacityMode.ALL, 30)));

        int clamped = GroundMarkerOverlay.resolveOverrideOpacity(250, config(OverrideOpacityMode.ALL, 30));
        assertEquals(255, GroundMarkerOverlay.applyOverrideOpacity(OPAQUE, OverrideOpacityMode.ALL, clamped).getAlpha());
    }

    @Test
    public void overrideOpacityModeUsesTheConfigDefaultWhenThePackHasNone() {
        assertEquals(OverrideOpacityMode.CAP,
                GroundMarkerOverlay.resolveOverrideOpacityMode(null, config(OverrideOpacityMode.CAP, 30)));
    }

    @Test
    public void overrideOpacityModeUsesThePackValueWhenCustomized() {
        assertEquals(OverrideOpacityMode.ALL,
                GroundMarkerOverlay.resolveOverrideOpacityMode(OverrideOpacityMode.ALL, config(OverrideOpacityMode.CAP, 30)));
    }

    @Test
    public void aPackCanTurnTheOverrideOffWhenTheConfigDefaultHasItOn() {
        assertEquals(OverrideOpacityMode.OFF,
                GroundMarkerOverlay.resolveOverrideOpacityMode(OverrideOpacityMode.OFF, config(OverrideOpacityMode.ALL, 30)));
    }

    @Test
    public void overrideColorActiveUsesTheConfigDefaultWhenThePackHasNone() {
        assertTrue(GroundMarkerOverlay.resolveOverrideColorActive(null, colorConfig(true)));
        assertFalse(GroundMarkerOverlay.resolveOverrideColorActive(null, colorConfig(false)));
    }

    @Test
    public void overrideColorActiveUsesThePackValueWhenCustomized() {
        assertTrue(GroundMarkerOverlay.resolveOverrideColorActive(true, colorConfig(false)));
    }

    @Test
    public void aPackCanTurnOverrideColorOffWhenTheConfigDefaultHasItOn() {
        assertFalse(GroundMarkerOverlay.resolveOverrideColorActive(false, colorConfig(true)));
    }

    @Test
    public void tilesKeepTheirOwnColorWhenOverrideColorIsOff() {
        assertEquals(TILE, GroundMarkerOverlay.resolveTileColor(TILE, PACK, false, colorConfig(false)));
    }

    @Test
    public void tilesWithoutAColorUseThePackDefaultColor() {
        assertEquals(PACK, GroundMarkerOverlay.resolveTileColor(null, PACK, false, colorConfig(false)));
    }

    @Test
    public void tilesWithNoColorAnywhereUseTheConfigOverrideColor() {
        assertEquals(CONFIG, GroundMarkerOverlay.resolveTileColor(null, null, false, colorConfig(false)));
    }

    /** Issue #57: a Ground Markers export can leave out "color", and that tile must still be drawn. */
    @Test
    public void importedTilesWithoutAColorAreDrawnYellowByDefault() {
        GroundMarkerPoint tile = gson.fromJson(
                "{\"regionId\":12612,\"regionX\":31,\"regionY\":34,\"z\":1,\"label\":\"36\"}",
                GroundMarkerPoint.class);

        assertNull(tile.getColor());
        assertEquals(Color.YELLOW,
                GroundMarkerOverlay.resolveTileColor(tile.getColor(), null, false, new TilePacksConfig() { }));
    }

    @Test
    public void activeOverrideColorDrawsEveryTileInThePackDefaultColor() {
        assertEquals(PACK, GroundMarkerOverlay.resolveTileColor(TILE, PACK, true, colorConfig(false)));
    }

    @Test
    public void activeOverrideColorFallsBackToTheConfigOverrideColorWhenThePackHasNoDefault() {
        assertEquals(CONFIG, GroundMarkerOverlay.resolveTileColor(TILE, null, true, colorConfig(false)));
    }

    @Test
    public void showLabelsUsesTheConfigDefaultWhenThePackHasNone() {
        assertTrue(GroundMarkerOverlay.resolveShowLabels(null, toggleConfig(true, false)));
        assertFalse(GroundMarkerOverlay.resolveShowLabels(null, toggleConfig(false, false)));
    }

    @Test
    public void showLabelsUsesThePackValueWhenCustomized() {
        assertTrue(GroundMarkerOverlay.resolveShowLabels(true, toggleConfig(false, false)));
        assertFalse(GroundMarkerOverlay.resolveShowLabels(false, toggleConfig(true, false)));
    }

    @Test
    public void drawTilesOnMinimapUsesTheConfigDefaultWhenThePackHasNone() {
        assertTrue(GroundMarkerOverlay.resolveDrawTilesOnMinimap(null, toggleConfig(false, true)));
        assertFalse(GroundMarkerOverlay.resolveDrawTilesOnMinimap(null, toggleConfig(false, false)));
    }

    @Test
    public void drawTilesOnMinimapUsesThePackValueWhenCustomized() {
        assertTrue(GroundMarkerOverlay.resolveDrawTilesOnMinimap(true, toggleConfig(false, false)));
        assertFalse(GroundMarkerOverlay.resolveDrawTilesOnMinimap(false, toggleConfig(false, true)));
    }

    private static TilePacksConfig config(OverrideOpacityMode mode, int overrideOpacity) {
        return new TilePacksConfig() {
            @Override
            public OverrideOpacityMode overrideOpacityMode() {
                return mode;
            }

            @Override
            public int overrideOpacity() {
                return overrideOpacity;
            }
        };
    }

    private static TilePacksConfig colorConfig(boolean overrideColorActive) {
        return new TilePacksConfig() {
            @Override
            public boolean overrideColorActive() {
                return overrideColorActive;
            }

            @Override
            public Color overrideColor() {
                return CONFIG;
            }
        };
    }

    private static TilePacksConfig toggleConfig(boolean showLabels, boolean drawTilesOnMinimap) {
        return new TilePacksConfig() {
            @Override
            public boolean showLabels() {
                return showLabels;
            }

            @Override
            public boolean drawTilesOnMinimmap() {
                return drawTilesOnMinimap;
            }
        };
    }
}