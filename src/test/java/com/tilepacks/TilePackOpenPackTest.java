package com.tilepacks;

import com.tilepacks.data.ColorTileMarker;
import com.tilepacks.logic.PointManager;
import com.tilepacks.logic.TilePackEditingManager;
import com.tilepacks.logic.TilePackManager;
import net.runelite.api.Client;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.WorldEntity;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import org.junit.Test;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class TilePackOpenPackTest extends TilePacksTest {
    private static final int BUNDLED_PACK_ID = 1; // Abyssal Sire
    private static final int PACK_REGION = 11850;

    @Test
    public void openingAPackRedrawsItsTilesWithTheSavedSettings() {
        TilePacksConfig config = new TilePacksConfig() {
            @Override
            public double borderWidth() {
                return 5.5;
            }
        };
        WorldView worldView = worldViewShowing(PACK_REGION);
        Client client = mock(Client.class);
        when(client.getTopLevelWorldView()).thenReturn(worldView);
        TilePackManager tilePackManager = new TilePackManager(gson, mock(ConfigManager.class), config);
        PointManager pointManager = new PointManager(tilePackManager, client);
        TilePackEditingManager editingManager = editingManager(client, tilePackManager, pointManager, config);

        tilePackManager.addEnabledPack(BUNDLED_PACK_ID);
        pointManager.loadPoints();
        Collection<ColorTileMarker> before = pointManager.getPoints().get(worldView);
        assertFalse(before.isEmpty());
        // No width on the markers means the overlay follows the plugin default
        before.forEach(marker -> assertNull(marker.getBorderWidth()));

        editingManager.openPack(BUNDLED_PACK_ID);

        Collection<ColorTileMarker> after = pointManager.getPoints().get(worldView);
        assertFalse(after.isEmpty());
        // The pack's own width is on the markers, so changing the plugin default no longer affects them
        after.forEach(marker -> assertEquals(Double.valueOf(5.5), marker.getBorderWidth()));
        assertEquals(Integer.valueOf(BUNDLED_PACK_ID), editingManager.getEditingPackId());
    }

    @Test
    public void openingAnUnknownPackDoesNotReloadOrStartEditing() {
        TilePacksConfig config = new TilePacksConfig() { };
        TilePackManager tilePackManager = new TilePackManager(gson, mock(ConfigManager.class), config);
        PointManager pointManager = mock(PointManager.class);
        TilePackEditingManager editingManager =
                editingManager(mock(Client.class), tilePackManager, pointManager, config);

        assertNull(editingManager.openPack(99999));

        assertNull(editingManager.getEditingPackId());
        verify(pointManager, never()).loadPoints();
    }

    private static TilePackEditingManager editingManager(Client client, TilePackManager tilePackManager,
                                                         PointManager pointManager, TilePacksConfig config) {
        return new TilePackEditingManager(client, tilePackManager, pointManager, config,
                mock(ChatboxPanelManager.class), mock(ClientThread.class));
    }

    /** A non instanced world view with one loaded region and no world entities. */
    @SuppressWarnings("unchecked")
    private static WorldView worldViewShowing(int regionId) {
        IndexedObjectSet<WorldEntity> noEntities = mock(IndexedObjectSet.class);
        when(noEntities.iterator()).thenReturn(Collections.emptyIterator());

        WorldView worldView = mock(WorldView.class);
        when(worldView.getMapRegions()).thenReturn(new int[]{regionId});
        when(worldView.contains(any(WorldPoint.class))).thenReturn(true);
        doReturn(noEntities).when(worldView).worldEntities();
        return worldView;
    }
}