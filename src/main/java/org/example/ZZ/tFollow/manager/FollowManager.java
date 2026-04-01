package org.example.ZZ.tFollow.manager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.example.ZZ.tFollow.Settings;
import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.network.NetworkMessenger;
import org.mineacademy.fo.Common;

import java.util.Set;
import java.util.UUID;

public final class FollowManager {

    private static final String FOLLOW_PERMISSION_PREFIX = "follows.";

    private final FollowStorage storage;
    private final NetworkMessenger messenger;

    public FollowManager(FollowStorage storage, NetworkMessenger messenger) {
        this.storage = storage;
        this.messenger = messenger;
    }

    public boolean follow(Player follower, String targetName) {
        if (follower.getName().equalsIgnoreCase(targetName)) {
            Common.tell(follower, "&cНельзя следить за собой.");
            return false;
        }

        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) {
            Common.tell(follower, "&cИгрок &f" + targetName + " &cне найден на этом сервере.");
            return false;
        }

        if (storage.isFollowing(follower.getUniqueId(), target.getUniqueId())) {
            Common.tell(follower, "&cВы уже следите за &f" + target.getName() + "&c.");
            return false;
        }

        int limit = getFollowLimit(follower);
        if (storage.getFollowCount(follower.getUniqueId()) >= limit) {
            Common.tell(follower, "&cДостигнут лимит слежки (&f" + limit + "&c). Используйте /unfollow, чтобы освободить слот.");
            return false;
        }

        storage.addFollow(follower.getUniqueId(), target.getUniqueId(), target.getName());
        messenger.sendFollowAdd(follower.getUniqueId(), target.getUniqueId(), target.getName());

        Common.tell(follower, "&7Вы начали следить за &f" + target.getName() + "&7.");
        return true;
    }

    public boolean unfollow(Player follower, String targetName) {
        UUID targetUuid = findFollowedByName(follower.getUniqueId(), targetName);
        if (targetUuid == null) {
            Common.tell(follower, "&cВы не следите за игроком &f" + targetName + "&c.");
            return false;
        }

        String resolvedName = storage.getStoredName(targetUuid);
        storage.removeFollow(follower.getUniqueId(), targetUuid);
        messenger.sendFollowRemove(follower.getUniqueId(), targetUuid);

        Common.tell(follower, "&7Вы перестали следить за &f" + resolvedName + "&7.");
        return true;
    }

    public void unfollow(Player follower, UUID targetUuid) {
        String name = storage.getStoredName(targetUuid);
        storage.removeFollow(follower.getUniqueId(), targetUuid);
        messenger.sendFollowRemove(follower.getUniqueId(), targetUuid);
        Common.tell(follower, "&7Вы перестали следить за &f" + name + "&7.");
    }

    public void unfollowAll(Player follower) {
        int count = storage.getFollowCount(follower.getUniqueId());
        if (count == 0) {
            Common.tell(follower, "&7Ваш список слежки уже пуст.");
            return;
        }

        storage.clearFollows(follower.getUniqueId());
        messenger.sendFollowClear(follower.getUniqueId());

        Common.tell(follower, "&7Слежка за &f" + count + " &7игрок(ами) отменена.");
    }

    public void notifyFollowersOnline(UUID targetUuid, String targetName, String serverName) {
        notifyFollowers(targetUuid, "&f" + targetName + " &7вошёл на сервер &f" + serverName + "&7.");
    }

    public void notifyFollowersOffline(UUID targetUuid, String targetName) {
        notifyFollowers(targetUuid, "&f" + targetName + " &7вышел из сети.");
    }

    private void notifyFollowers(UUID targetUuid, String message) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (storage.isFollowing(online.getUniqueId(), targetUuid)) {
                Common.tell(online, message);
            }
        }
    }

    public int getFollowLimit(Player player) {
        return player.getEffectivePermissions().stream()
                .map(PermissionAttachmentInfo::getPermission)
                .filter(perm -> perm.startsWith(FOLLOW_PERMISSION_PREFIX))
                .map(perm -> perm.substring(FOLLOW_PERMISSION_PREFIX.length()))
                .filter(suffix -> suffix.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(Settings.DEFAULT_FOLLOW_LIMIT);
    }

    private UUID findFollowedByName(UUID follower, String targetName) {
        for (UUID uuid : storage.getFollows(follower)) {
            if (storage.getStoredName(uuid).equalsIgnoreCase(targetName)) {
                return uuid;
            }
        }
        return null;
    }
}
