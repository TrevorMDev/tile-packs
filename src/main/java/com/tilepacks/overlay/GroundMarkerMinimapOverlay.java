package com.tilepacks.overlay;

import com.google.common.collect.Multimap;
import com.tilepacks.logic.PointManager;
import com.tilepacks.TilePacksConfig;
import com.tilepacks.data.ColorTileMarker;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

import javax.inject.Inject;
import java.awt.*;

/**
 * Manages the drawing of the markers on the minimap
 */
@Slf4j
public class GroundMarkerMinimapOverlay extends Overlay {
    private final PointManager pointManager;
    private final Client client;
    private final TilePacksConfig config;

    @Inject
    public GroundMarkerMinimapOverlay(PointManager pointManager, Client client, TilePacksConfig config) {
        this.pointManager = pointManager;
        this.client = client;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setPriority(PRIORITY_LOW);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    @Override
    public Dimension render(Graphics2D graphics) {
        final Multimap<WorldView, ColorTileMarker> points = pointManager.getPoints();
        if (points.isEmpty()) {
            return null;
        }
        for (WorldView worldView : points.keySet()) {
            for (final ColorTileMarker point : points.get(worldView)) {
                // Each pack decides for itself, the config only supplies the default
                if (!GroundMarkerOverlay.resolveDrawTilesOnMinimap(point.getDrawTilesOnMinimap(), config)) {
                    continue;
                }

                WorldPoint worldPoint = point.getWorldPoint();
                if (worldPoint.getPlane() != worldView.getPlane()) {
                    continue;
                }

                Color tileColor = GroundMarkerOverlay.resolveTileColor(point.getColor(), point.getDefaultColor(),
                        GroundMarkerOverlay.resolveOverrideColorActive(point.getOverrideColorActive(), config), config);

                drawOnMinimap(graphics, worldView, worldPoint, tileColor);
            }
        }

        return null;
    }

    private void drawOnMinimap(Graphics2D graphics, WorldView worldView, WorldPoint point, Color color) {
        LocalPoint localPoint = LocalPoint.fromWorld(worldView, point);
        if (localPoint == null)
        {
            return;
        }

        int x = localPoint.getX() & -Perspective.LOCAL_TILE_SIZE;
        int y = localPoint.getY() & -Perspective.LOCAL_TILE_SIZE;

        Point mp1 = Perspective.localToMinimap(client, new LocalPoint(x, y, worldView.getId()));
        Point mp2 = Perspective.localToMinimap(client, new LocalPoint(x, y + Perspective.LOCAL_TILE_SIZE, worldView.getId()));
        Point mp3 = Perspective.localToMinimap(client, new LocalPoint(x + Perspective.LOCAL_TILE_SIZE, y + Perspective.LOCAL_TILE_SIZE, worldView.getId()));
        Point mp4 = Perspective.localToMinimap(client, new LocalPoint(x + Perspective.LOCAL_TILE_SIZE, y, worldView.getId()));

        if (mp1 == null || mp2 == null || mp3 == null || mp4 == null) {
            return;
        }

        Polygon poly = new Polygon();
        poly.addPoint(mp1.getX(), mp1.getY());
        poly.addPoint(mp2.getX(), mp2.getY());
        poly.addPoint(mp3.getX(), mp3.getY());
        poly.addPoint(mp4.getX(), mp4.getY());

        Stroke stroke = new BasicStroke(1f);
        graphics.setStroke(stroke);
        graphics.setColor(color);
        graphics.drawPolygon(poly);
    }
}