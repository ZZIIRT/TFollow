package org.example.ZZ.tFollow.command;

import org.example.ZZ.tFollow.manager.FollowManager;
import org.mineacademy.fo.command.SimpleCommand;

public final class UnfollowAllCommand extends SimpleCommand {

    private final FollowManager manager;

    public UnfollowAllCommand(FollowManager manager) {
        super("unfollowall");
        this.manager = manager;
        setDescription("Очистить весь список слежки");
    }

    @Override
    protected void onCommand() {
        checkConsole();
        manager.unfollowAll(getPlayer());
    }
}
