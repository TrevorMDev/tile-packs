package com.tilepacks;

import com.google.gson.Gson;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.util.Providers;
import net.runelite.api.Client;
import net.runelite.api.WorldView;
import net.runelite.api.events.WorldViewLoaded;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The plugin must stay inert, and safe to call, when the saved data can't be migrated. */
public class TilePacksPluginMigrationFailureTest extends TilePacksTest {
    private static final String CURRENT_VERSION = "5";
    // Not a number, so the migration throws before it writes anything
    private static final String BROKEN_VERSION = "broken";

    private final Client client = mock(Client.class);
    private final ConfigManager configManager = mock(ConfigManager.class);
    private final ClientToolbar clientToolbar = mock(ClientToolbar.class);
    private final OverlayManager overlayManager = mock(OverlayManager.class);
    private final ChatMessageManager chatMessageManager = mock(ChatMessageManager.class);
    private final ColorPickerManager colorPickerManager = mock(ColorPickerManager.class);
    private final ChatboxPanelManager chatboxPanelManager = mock(ChatboxPanelManager.class);
    private final KeyManager keyManager = mock(KeyManager.class);
    private final ClientThread clientThread = mock(ClientThread.class);

    private final TilePacksPlugin plugin = new TilePacksPlugin();

    @Before
    public void injectPlugin() {
        Guice.createInjector(new AbstractModule() {
            @Override
            protected void configure() {
                // Providers, so Guice does not try to inject members into the mocks
                bind(Client.class).toProvider(Providers.of(client));
                bind(ConfigManager.class).toProvider(Providers.of(configManager));
                bind(ClientToolbar.class).toProvider(Providers.of(clientToolbar));
                bind(OverlayManager.class).toProvider(Providers.of(overlayManager));
                bind(ChatMessageManager.class).toProvider(Providers.of(chatMessageManager));
                bind(ColorPickerManager.class).toProvider(Providers.of(colorPickerManager));
                bind(ChatboxPanelManager.class).toProvider(Providers.of(chatboxPanelManager));
                bind(KeyManager.class).toProvider(Providers.of(keyManager));
                bind(ClientThread.class).toProvider(Providers.of(clientThread));
                bind(TilePacksConfig.class).toInstance(new TilePacksConfig() { });
                bind(Gson.class).toInstance(gson);
            }
        }).injectMembers(plugin);
    }

    @Test
    public void failedStartupInitializesNothingAndReportsInChat() throws Exception {
        givenSavedVersion(BROKEN_VERSION);

        plugin.startUp();

        verify(chatMessageManager).queue(any(QueuedMessage.class));
        verify(clientToolbar, never()).addNavigation(any(NavigationButton.class));
        verify(overlayManager, never()).add(any(Overlay.class));
        verify(keyManager, never()).registerKeyListener(any(KeyListener.class));
    }

    @Test
    public void eventsAndShutDownAreSafeAfterAFailedStartup() throws Exception {
        givenSavedVersion(BROKEN_VERSION);
        plugin.startUp();

        plugin.onWorldViewLoaded(new WorldViewLoaded(mock(WorldView.class)));
        plugin.onConfigChanged(hidePluginChanged());
        plugin.shutDown();

        verify(clientToolbar, never()).addNavigation(any());
        verify(clientToolbar, never()).removeNavigation(any());
        verify(overlayManager, never()).remove(any(Overlay.class));
    }

    @Test
    public void failedProfileChangeDropsTheOldProfilesObjects() throws Exception {
        givenSavedVersion(CURRENT_VERSION);
        plugin.startUp();
        verify(clientToolbar).addNavigation(any());

        givenSavedVersion(BROKEN_VERSION);
        plugin.onProfileChanged(new ProfileChanged());

        WorldView worldView = mock(WorldView.class);
        plugin.onWorldViewLoaded(new WorldViewLoaded(worldView));
        plugin.onConfigChanged(hidePluginChanged());
        plugin.shutDown();

        // Once each: added by the good start, removed by the restart, and never touched again
        verify(clientToolbar, times(1)).addNavigation(any());
        verify(clientToolbar, times(1)).removeNavigation(any());
        verify(worldView, never()).getMapRegions();
    }

    @Test
    public void changingToAGoodProfileAfterAFailureStartsThePlugin() throws Exception {
        givenSavedVersion(BROKEN_VERSION);
        plugin.startUp();

        givenSavedVersion(CURRENT_VERSION);
        plugin.onProfileChanged(new ProfileChanged());

        verify(clientToolbar).addNavigation(any());
        verify(keyManager).registerKeyListener(any(KeyListener.class));
    }

    private void givenSavedVersion(String version) {
        when(configManager.getConfiguration("tilePacks", "tilePacksVersion")).thenReturn(version);
    }

    private static ConfigChanged hidePluginChanged() {
        ConfigChanged event = new ConfigChanged();
        event.setGroup(TilePacksConfig.GROUP);
        event.setKey("hidePlugin");
        return event;
    }
}
