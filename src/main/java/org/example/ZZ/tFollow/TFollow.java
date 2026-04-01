package org.example.ZZ.tFollow;

import org.example.ZZ.tFollow.command.FollowCommand;
import org.example.ZZ.tFollow.command.FollowsCommand;
import org.example.ZZ.tFollow.command.UnfollowAllCommand;
import org.example.ZZ.tFollow.command.UnfollowCommand;
import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.listener.PlayerListener;
import org.example.ZZ.tFollow.manager.FollowManager;
import org.example.ZZ.tFollow.network.NetworkMessenger;
import org.mineacademy.fo.plugin.SimplePlugin;

public final class TFollow extends SimplePlugin {

    private FollowStorage storage;
    private NetworkMessenger messenger;
    private FollowManager manager;

    @Override
    protected void onPluginStart() {
        storage = new FollowStorage(getDataFolder(), getLogger());
        storage.load();

        messenger = new NetworkMessenger(this, storage);
        messenger.register();

        manager = new FollowManager(storage, messenger);
        messenger.setFollowManager(manager);
    }

    @Override
    protected void onPluginStop() {
        storage.save();
        messenger.unregister();
    }

    @Override
    protected void onReloadablesStart() {
        new FollowCommand(manager).register();
        new UnfollowCommand(manager).register();
        new UnfollowAllCommand(manager).register();
        new FollowsCommand(storage, manager).register();

        registerEvents(new PlayerListener(messenger, storage));
    }
}
