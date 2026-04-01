package org.example.ZZ.tFollow.menu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.manager.FollowManager;
import org.mineacademy.fo.menu.MenuPagged;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.remain.CompMaterial;

import java.util.ArrayList;
import java.util.UUID;

public final class FollowsMenu extends MenuPagged<UUID> {

    private final FollowStorage storage;
    private final FollowManager manager;

    public FollowsMenu(Player viewer, FollowStorage storage, FollowManager manager) {
        super(27, null, new ArrayList<>(storage.getFollows(viewer.getUniqueId())), false);
        this.storage = storage;
        this.manager = manager;
        setTitle("&8Слежка");
    }

    @Override
    protected ItemStack convertToItemStack(UUID targetUuid) {
        String name = storage.getStoredName(targetUuid);
        boolean online = Bukkit.getPlayer(targetUuid) != null;

        CompMaterial material = online ? CompMaterial.LIME_CONCRETE : CompMaterial.GRAY_CONCRETE;

        return ItemCreator
                .of(material, (online ? "&a" : "&7") + name,
                        online ? "&2● Онлайн" : "&8● Оффлайн",
                        "",
                        "&7Нажмите, чтобы прекратить слежку")
                .make();
    }

    @Override
    protected void onPageClick(Player player, UUID targetUuid, ClickType click) {
        manager.unfollow(player, targetUuid);
        player.closeInventory();
    }
}
