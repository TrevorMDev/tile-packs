package com.tilepacks.overlay;

import com.google.common.base.Strings;
import com.google.common.collect.Multimap;
import com.tilepacks.logic.PointManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.TilePacksConfig.OverrideOpacityMode;
import com.tilepacks.data.ColorTileMarker;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.*;

import javax.annotation.Nullable;
import javax.inject.Inject;
import java.awt.*;

/**
 * Manages the drawing of the markers on ground
 */
public class GroundMarkerOverlay extends Overlay {
    private static final int MAX_DRAW_DISTANCE = 32;

    private final PointManager pointManager;
    private final Client client;
    private final TilePacksConfig config;

    @Inject
    public GroundMarkerOverlay(PointManager pointManager, Client client, TilePacksConfig config) {
        this.pointManager = pointManager;
        this.client = client;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setPriority(PRIORITY_LOW);
        setLayer(OverlayLayer.ABOVE_SCENE);
    }

    @Override
    public Dimension render(Graphics2D graphics) {
        final Multimap<WorldView, ColorTileMarker> points = pointManager.getPoints();
        if (points.isEmpty()) {
            return null;
        }

        // Tiles of the same pack share a width, so the stroke is only rebuilt when the width changes
        Stroke stroke = null;
        double strokeWidth = 0;
        for (WorldView worldView : points.keySet()) {
            for (final ColorTileMarker point : points.get(worldView)) {
                WorldPoint worldPoint = point.getWorldPoint();
                if (worldPoint.getPlane() != worldView.getPlane()) {
                    continue;
                }

                Color tileColor = resolveTileColor(point.getColor(), point.getDefaultColor(),
                        resolveOverrideColorActive(point.getOverrideColorActive(), config), config);

                String label = null;
                if (resolveShowLabels(point.getShowLabels(), config)) {
                    label = point.getLabel();
                }

                double borderWidth = resolveBorderWidth(point.getBorderWidth(), config);
                if (stroke == null || borderWidth != strokeWidth) {
                    stroke = new BasicStroke((float) borderWidth);
                    strokeWidth = borderWidth;
                }

                drawTile(graphics, worldView, point, tileColor, label, stroke);
            }
        }

        return null;
    }

    private void drawTile(Graphics2D graphics, WorldView worldView, ColorTileMarker marker, Color color, @Nullable String label, Stroke borderStroke) {
        WorldPoint point = marker.getWorldPoint();
        if (client.getLocalPlayer().getWorldView().isTopLevel())
        {
            WorldPoint playerLocation = client.getLocalPlayer().getWorldLocation();

            if (point.distanceTo(playerLocation) >= MAX_DRAW_DISTANCE)
            {
                return;
            }
        }

        LocalPoint lp = LocalPoint.fromWorld(worldView, point);
        if (lp == null) {
            return;
        }

        Polygon poly = Perspective.getCanvasTilePoly(client, lp);
        if (poly != null) {
            Color borderColor = applyOverrideOpacity(color,
                    resolveOverrideOpacityMode(marker.getOverrideOpacityMode(), config),
                    resolveOverrideOpacity(marker.getOverrideOpacity(), config));
            int fillOpacity = resolveFillOpacity(marker.getFillOpacity(), config);
            OverlayUtil.renderPolygon(graphics, poly, borderColor, new Color(0, 0, 0, fillOpacity), borderStroke);
        }

        if (!Strings.isNullOrEmpty(label)) {
            Point canvasTextLocation = Perspective.getCanvasTextLocation(client, graphics, lp, label, 0);
            if (canvasTextLocation != null) {
                OverlayUtil.renderTextLocation(graphics, canvasTextLocation, label, color);
            }
        }
    }

    //TODO the functions below this line should be extracted to another file. This file should be focused on drawing only, and told what values to draw.

    /**
     * Returns whether a pack shows its tile labels. A pack that has customized it wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client.
     */
    static boolean resolveShowLabels(@Nullable Boolean packShowLabels, TilePacksConfig config) {
        return packShowLabels != null ? packShowLabels : config.showLabels();
    }

    /**
     * Returns whether a pack draws its tiles on the minimap. A pack that has customized it wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client, and shared with the minimap overlay.
     */
    static boolean resolveDrawTilesOnMinimap(@Nullable Boolean packDrawTilesOnMinimap, TilePacksConfig config) {
        return packDrawTilesOnMinimap != null ? packDrawTilesOnMinimap : config.drawTilesOnMinimmap();
    }

    /**
     * Returns whether a pack draws every tile in its default color. A pack that has customized it wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client, and shared with the minimap overlay.
     */
    static boolean resolveOverrideColorActive(@Nullable Boolean packOverrideColorActive, TilePacksConfig config) {
        return packOverrideColorActive != null ? packOverrideColorActive : config.overrideColorActive();
    }

    /**
     * Returns the color a tile is drawn in. A pack without a default color uses the config override color instead.
     * With override color active every tile uses that pack color, otherwise a tile keeps its own color.
     * Package private and static so it can be unit tested without a client, and shared with the minimap overlay.
     */
    static Color resolveTileColor(@Nullable Color tileColor, @Nullable Color packDefaultColor,
                                  boolean overrideColorActive, TilePacksConfig config) {
        Color packColor = packDefaultColor != null ? packDefaultColor : config.overrideColor();
        if (overrideColorActive) {
            return packColor;
        }
        return tileColor != null ? tileColor : packColor;
    }

    /**
     * Returns the fill alpha (0-255) for a tile. A pack that has customized its fill opacity wins, otherwise the plugin config default is used.
     * The value is clamped so a bad saved or config value can never make the Color constructor throw.
     * Package private and static so it can be unit tested without a client.
     */
    static int resolveFillOpacity(@Nullable Integer packFillOpacity, TilePacksConfig config) {
        int fillOpacity = packFillOpacity != null ? packFillOpacity : config.fillOpacity();
        return Math.max(0, Math.min(TilePacksConfig.MAX_FILL_OPACITY, fillOpacity));
    }

    /**
     * Returns the border width for a tile. A pack that has customized its border width wins, otherwise the plugin config default is used.
     * The value is clamped to the range the pack editor allows, because @Range does not apply to double config items.
     * Package private and static so it can be unit tested without a client.
     */
    static double resolveBorderWidth(@Nullable Double packBorderWidth, TilePacksConfig config) {
        double borderWidth = packBorderWidth != null ? packBorderWidth : config.borderWidth();
        return Math.max(0, Math.min(TilePacksConfig.MAX_BORDER_WIDTH, borderWidth));
    }

    /**
     * Returns the override opacity (0-100) for a tile. A pack that has customized it wins, otherwise the plugin config default is used.
     * The value is clamped so a bad saved or config value can never produce an invalid alpha.
     * Package private and static so it can be unit tested without a client.
     */
    static int resolveOverrideOpacity(@Nullable Integer packOverrideOpacity, TilePacksConfig config) {
        int overrideOpacity = packOverrideOpacity != null ? packOverrideOpacity : config.overrideOpacity();
        return Math.max(0, Math.min(TilePacksConfig.MAX_OVERRIDE_OPACITY, overrideOpacity));
    }

    /**
     * Returns the override opacity mode for a tile. A pack that has customized it wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client.
     */
    static OverrideOpacityMode resolveOverrideOpacityMode(@Nullable OverrideOpacityMode packMode, TilePacksConfig config) {
        return packMode != null ? packMode : config.overrideOpacityMode();
    }

    /**
     * Returns the color with the override opacity (0-100) applied for the mode. The RGB stays the same.
     * ALL sets the alpha to the override opacity; CAP only lowers alpha that is above it.
     * Package private and static so it can be unit tested without a client.
     */
    static Color applyOverrideOpacity(Color color, OverrideOpacityMode mode, int overrideOpacity) {
        if (mode == OverrideOpacityMode.OFF) {
            return color;
        }
        int overrideAlpha = Math.round(overrideOpacity * 255f / 100f);
        int alpha = mode == OverrideOpacityMode.CAP ? Math.min(color.getAlpha(), overrideAlpha) : overrideAlpha;
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}