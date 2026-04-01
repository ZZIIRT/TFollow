package org.example.ZZ.tFollow.network;

public final class NetworkMessage {

    private NetworkMessage() {}

    public enum Type {
        FOLLOW_ADD,
        FOLLOW_REMOVE,
        FOLLOW_CLEAR,
        PLAYER_ONLINE,
        PLAYER_OFFLINE
    }
}
