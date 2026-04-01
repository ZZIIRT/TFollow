package org.example.ZZ.tFollow.command;

import org.example.ZZ.tFollow.manager.FollowManager;
import org.mineacademy.fo.command.SimpleCommand;

public final class FollowCommand extends SimpleCommand {

    private final FollowManager manager;

    public FollowCommand(FollowManager manager) {
        super("follow");
        this.manager = manager;
        setDescription("Начать слежку за игроком");
        setUsage("<ник>");
    }

    @Override
    protected void onCommand() {
        checkConsole();
        checkArgs(1, "Укажите ник игрока. Использование: /follow <ник>");
        manager.follow(getPlayer(), args[0]);
    }
}
