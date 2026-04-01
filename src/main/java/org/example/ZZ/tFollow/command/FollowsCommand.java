package org.example.ZZ.tFollow.command;

import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.manager.FollowManager;
import org.example.ZZ.tFollow.menu.FollowsMenu;
import org.mineacademy.fo.command.SimpleCommand;

public final class FollowsCommand extends SimpleCommand {

    private final FollowStorage storage;
    private final FollowManager manager;

    public FollowsCommand(FollowStorage storage, FollowManager manager) {
        super("follows");
        this.storage = storage;
        this.manager = manager;
        setDescription("Открыть меню отслеживаемых игроков");
    }

    @Override
    protected void onCommand() {
        checkConsole();
        new FollowsMenu(getPlayer(), storage, manager).displayTo(getPlayer());
    }
}
