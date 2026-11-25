package com.tilepacks.ui.overlay;

import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class GroundMarkerOverlayTest {
    private static final Color OPAQUE = new Color(10, 20, 30, 255);
    private static final Color FAINT = new Color(10, 20, 30, 40);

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
}