package com.tilepacks;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ListMultimap;
import com.tilepacks.data.ColorTileMarker;
import com.tilepacks.data.GroundMarkerPoint;
import com.tilepacks.data.TilePack;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.WorldEntity;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;

import javax.annotation.Nullable;
import javax.inject.Inject;
import java.awt.Color;
import java.util.*;

/**
 * This class is responsible for translating the tile packs into drawable points
 */
@Slf4j
@Value
public class PointManager {

    @Getter
    @NonFinal
    private volatile ImmutableListMultimap<WorldView, ColorTileMarker> points = ImmutableListMultimap.of();

    @NonFinal
    private Map<Integer, ActiveRegionPoints> activePointsByRegion;

    private final TilePackManager tilePackManager;
    private final Client client;

    @Inject
    PointManager(TilePackManager tilePackManager, Client client) {
        this.tilePackManager = tilePackManager;
        this.client = client;
    }

    /** The active points of one region. packs holds the pack each point came from, at the same index. */
    private static class ActiveRegionPoints {
        final List<GroundMarkerPoint> points = new ArrayList<>();
        final List<TilePack> packs = new ArrayList<>();
    }

    //loads the points from the packs for the players active regions
    public synchronized void loadPoints() {
        activePointsByRegion = null;
        ListMultimap<WorldView, ColorTileMarker> updatedPoints = ArrayListMultimap.create();

        WorldView worldView = client.getTopLevelWorldView();
        if (worldView == null)
        {
            points = ImmutableListMultimap.copyOf(updatedPoints);
            return;
        }

        addWorldViewPoints(updatedPoints, worldView);

        for (WorldEntity we : worldView.worldEntities())
        {
            addWorldViewPoints(updatedPoints, we.getWorldView());
        }

        points = ImmutableListMultimap.copyOf(updatedPoints);
    }

    public synchronized void loadWorldViewPoints(WorldView worldView)
    {
        ListMultimap<WorldView, ColorTileMarker> updatedPoints = ArrayListMultimap.create(points);
        updatedPoints.removeAll(worldView);
        addWorldViewPoints(updatedPoints, worldView);
        points = ImmutableListMultimap.copyOf(updatedPoints);
    }

    private void addWorldViewPoints(ListMultimap<WorldView, ColorTileMarker> updatedPoints, WorldView worldView)
    {
        int[] regions = worldView.getMapRegions();
        if (regions == null)
        {
            return;
        }

        for (int regionId : regions)
        {
            ActiveRegionPoints regionPoints = getActiveRegionPoints(regionId);
            Collection<ColorTileMarker> colorTileMarkers = translateToColorTileMarker(worldView, regionPoints);
            updatedPoints.putAll(worldView, colorTileMarkers);
        }
    }

    //gets the active points for a region, loading and indexing all enabled packs once.
    synchronized List<GroundMarkerPoint> getActivePoints(int regionId) {
        ActiveRegionPoints regionPoints = getActiveRegionPoints(regionId);
        if (regionPoints == null) {
            return Collections.emptyList();
        }
        return regionPoints.points;
    }

    @Nullable
    private synchronized ActiveRegionPoints getActiveRegionPoints(int regionId) {
        if (activePointsByRegion == null)
        {
            activePointsByRegion = new HashMap<>();
            Set<Integer> enabledPacks = new HashSet<>(tilePackManager.getEnabledPacks());
            for (Map.Entry<Integer, TilePack> pack : tilePackManager.getTilePacks().entrySet()) {
                if (!enabledPacks.contains(pack.getKey())) {
                    continue;
                }

                List<GroundMarkerPoint> markers = pack.getValue().parsedPackTiles;
                if (markers == null) {
                    log.warn("Skipping tile pack {} because its tile data is invalid", pack.getKey());
                    continue;
                }
                for (GroundMarkerPoint marker : markers)
                {
                    // Stays null when the tile and the pack have no color, the overlay then uses the config override color
                    Color markerColor = marker.getColor();
                    if (markerColor == null) {
                        markerColor = pack.getValue().defaultColor;
                    }
                    GroundMarkerPoint resolvedMarker = new GroundMarkerPoint(
                            marker.getRegionId(), marker.getRegionX(), marker.getRegionY(), marker.getZ(),
                            markerColor, marker.getLabel());
                    ActiveRegionPoints regionPoints = activePointsByRegion
                            .computeIfAbsent(resolvedMarker.getRegionId(), key -> new ActiveRegionPoints());
                    regionPoints.points.add(resolvedMarker);
                    regionPoints.packs.add(pack.getValue());
                }
            }

        }

        return activePointsByRegion.get(regionId);
    }

    private Collection<ColorTileMarker> translateToColorTileMarker(WorldView wv, @Nullable ActiveRegionPoints regionPoints)
    {
        if (regionPoints == null || regionPoints.points.isEmpty())
        {
            return Collections.emptyList();
        }

        List<ColorTileMarker> markers = new ArrayList<>();
        for (int i = 0; i < regionPoints.points.size(); i++)
        {
            GroundMarkerPoint point = regionPoints.points.get(i);
            TilePack pack = regionPoints.packs.get(i);
            WorldPoint worldPoint = WorldPoint.fromRegion(point.getRegionId(), point.getRegionX(), point.getRegionY(), point.getZ());
            for (WorldPoint localWorldPoint : WorldPoint.toLocalInstance(wv, worldPoint))
            {
                markers.add(new ColorTileMarker(localWorldPoint, point.getColor(), point.getLabel(),
                        pack.fillOpacity, pack.borderWidth, pack.overrideOpacity, pack.overrideOpacityMode,
                        pack.defaultColor, pack.overrideColorActive, pack.drawTilesOnMinimap, pack.showLabels));
            }
        }
        return markers;
    }
}