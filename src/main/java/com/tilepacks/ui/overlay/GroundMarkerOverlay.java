package com.tilepacks.ui.overlay;

import com.google.common.base.Strings;
import com.google.common.collect.Multimap;
import com.tilepacks.PointManager;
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

                Color tileColor;
                if (config.overrideColorActive()) {
                    tileColor = config.overrideColor();
                } else {
                    tileColor = point.getColor();
                }

                String label = null;
                if (config.showLabels()) {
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

    /**
     * Returns the fill alpha for a tile. A pack that has customized its fill opacity wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client.
     */
    static int resolveFillOpacity(@Nullable Integer packFillOpacity, TilePacksConfig config) {
        return packFillOpacity != null ? packFillOpacity : config.fillOpacity();
    }

    /**
     * Returns the border width for a tile. A pack that has customized its border width wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client.
     */
    static double resolveBorderWidth(@Nullable Double packBorderWidth, TilePacksConfig config) {
        return packBorderWidth != null ? packBorderWidth : config.borderWidth();
    }

    /**
     * Returns the override opacity (0-100) for a tile. A pack that has customized it wins, otherwise the plugin config default is used.
     * Package private and static so it can be unit tested without a client.
     */
    static int resolveOverrideOpacity(@Nullable Integer packOverrideOpacity, TilePacksConfig config) {
        return packOverrideOpacity != null ? packOverrideOpacity : config.overrideOpacity();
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