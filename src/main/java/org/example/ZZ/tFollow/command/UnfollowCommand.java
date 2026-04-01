package org.example.ZZ.tFollow.command;

import org.example.ZZ.tFollow.manager.FollowManager;
import org.mineacademy.fo.command.SimpleCommand;

public final class UnfollowCommand extends SimpleCommand {

    private final FollowManager manager;

    public UnfollowCommand(FollowManager manager) {
        super("unfollow");
        this.manager = manager;
        setDescription("Прекратить слежку за игроком");
        setUsage("<ник>");
    }

    @Override
    protected void onCommand() {
        checkConsole();
        checkArgs(1, "Укажите ник игрока. Использование: /unfollow <ник>");
        manager.unfollow(getPlayer(), args[0]);
    }
}
