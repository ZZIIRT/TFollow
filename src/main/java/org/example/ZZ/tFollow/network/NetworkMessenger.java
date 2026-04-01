package org.example.ZZ.tFollow.network;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.example.ZZ.tFollow.data.FollowStorage;
import org.example.ZZ.tFollow.manager.FollowManager;

import java.io.*;
import java.util.UUID;
import java.util.logging.Level;

public final class NetworkMessenger implements PluginMessageListener {

    private static final String BUNGEECORD_CHANNEL = "BungeeCord";
    private static final String SYNC_CHANNEL = "tfollow:sync";

    private final Plugin plugin;
    private final FollowStorage storage;
    private FollowManager followManager;

    public NetworkMessenger(Plugin plugin, FollowStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void setFollowManager(FollowManager followManager) {
        this.followManager = followManager;
    }

    public void register() {
        Bukkit.getServer().getMessenger().registerOutgoingPluginChannel(plugin, BUNGEECORD_CHANNEL);
        Bukkit.getServer().getMessenger().registerIncomingPluginChannel(plugin, SYNC_CHANNEL, this);
    }

    public void unregister() {
        Bukkit.getServer().getMessenger().unregisterOutgoingPluginChannel(plugin, BUNGEECORD_CHANNEL);
        Bukkit.getServer().getMessenger().unregisterIncomingPluginChannel(plugin, SYNC_CHANNEL, this);
    }

    public void sendFollowAdd(UUID follower, UUID target, String targetName) {
        sendMessage(NetworkMessage.Type.FOLLOW_ADD + "|" + follower + "|" + target + "|" + targetName);
    }

    public void sendFollowRemove(UUID follower, UUID target) {
        sendMessage(NetworkMessage.Type.FOLLOW_REMOVE + "|" + follower + "|" + target);
    }

    public void sendFollowClear(UUID follower) {
        sendMessage(NetworkMessage.Type.FOLLOW_CLEAR + "|" + follower);
    }

    public void sendPlayerOnline(UUID playerUuid, String playerName, String serverName) {
        sendMessage(NetworkMessage.Type.PLAYER_ONLINE + "|" + playerUuid + "|" + playerName + "|" + serverName);
    }

    public void sendPlayerOffline(UUID playerUuid, String playerName) {
        sendMessage(NetworkMessage.Type.PLAYER_OFFLINE + "|" + playerUuid + "|" + playerName);
    }

    private void sendMessage(String payload) {
        Player sender = Bukkit.getOnlinePlayers().stream().findFirst().orElse(null);
        if (sender == null) {
            return;
        }

        try {
            ByteArrayOutputStream messageBuffer = new ByteArrayOutputStream();
            DataOutputStream messageStream = new DataOutputStream(messageBuffer);
            messageStream.writeUTF(payload);
            byte[] messageBytes = messageBuffer.toByteArray();

            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("Forward");
            out.writeUTF("ALL");
            out.writeUTF(SYNC_CHANNEL);
            out.writeShort(messageBytes.length);
            out.write(messageBytes);

            sender.sendPluginMessage(plugin, BUNGEECORD_CHANNEL, out.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Ошибка отправки сетевого сообщения", e);
        }
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] rawMessage) {
        if (!channel.equals(SYNC_CHANNEL)) {
            return;
        }

        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(rawMessage));
            handleMessage(in.readUTF());
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Ошибка чтения сетевого сообщения", e);
        }
    }

    private void handleMessage(String payload) {
        String[] parts = payload.split("\\|", -1);
        if (parts.length < 2) {
            return;
        }

        NetworkMessage.Type type;
        try {
            type = NetworkMessage.Type.valueOf(parts[0]);
        } catch (IllegalArgumentException e) {
            return;
        }

        switch (type) {
            case FOLLOW_ADD -> handleFollowAdd(parts);
            case FOLLOW_REMOVE -> handleFollowRemove(parts);
            case FOLLOW_CLEAR -> handleFollowClear(parts);
            case PLAYER_ONLINE -> handlePlayerOnline(parts);
            case PLAYER_OFFLINE -> handlePlayerOffline(parts);
        }
    }

    private void handleFollowAdd(String[] parts) {
        if (parts.length < 4) return;
        storage.addFollow(UUID.fromString(parts[1]), UUID.fromString(parts[2]), parts[3]);
    }

    private void handleFollowRemove(String[] parts) {
        if (parts.length < 3) return;
        storage.removeFollow(UUID.fromString(parts[1]), UUID.fromString(parts[2]));
    }

    private void handleFollowClear(String[] parts) {
        if (parts.length < 2) return;
        storage.clearFollows(UUID.fromString(parts[1]));
    }

    private void handlePlayerOnline(String[] parts) {
        if (parts.length < 4) return;
        UUID targetUuid = UUID.fromString(parts[1]);
        storage.updateName(targetUuid, parts[2]);
        followManager.notifyFollowersOnline(targetUuid, parts[2], parts[3]);
    }

    private void handlePlayerOffline(String[] parts) {
        if (parts.length < 3) return;
        followManager.notifyFollowersOffline(UUID.fromString(parts[1]), parts[2]);
    }
}
