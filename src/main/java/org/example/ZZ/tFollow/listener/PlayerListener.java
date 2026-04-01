package org.example.ZZ.tFollow.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.example.ZZ.tFollow.Settings;
import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.network.NetworkMessenger;

public final class PlayerListener implements Listener {

    private final NetworkMessenger messenger;
    private final FollowStorage storage;

    public PlayerListener(NetworkMessenger messenger, FollowStorage storage) {
        this.messenger = messenger;
        this.storage = storage;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        storage.updateName(event.getPlayer().getUniqueId(), event.getPlayer().getName());
        messenger.sendPlayerOnline(
                event.getPlayer().getUniqueId(),
                event.getPlayer().getName(),
                Settings.SERVER_NAME
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        messenger.sendPlayerOffline(
                event.getPlayer().getUniqueId(),
                event.getPlayer().getName()
        );
    }
}
