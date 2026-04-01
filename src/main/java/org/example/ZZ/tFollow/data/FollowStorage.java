package org.example.ZZ.tFollow.data;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public final class FollowStorage {

    private final Map<UUID, Set<UUID>> follows = new HashMap<>();
    private final Map<UUID, String> playerNames = new HashMap<>();
    private final File storageFile;
    private final Logger logger;

    public FollowStorage(File dataFolder, Logger logger) {
        this.storageFile = new File(dataFolder, "follows.yml");
        this.logger = logger;
    }

    public void load() {
        if (!storageFile.exists()) {
            return;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(storageFile);

        ConfigurationSection followsSection = yaml.getConfigurationSection("follows");
        if (followsSection != null) {
            for (String key : followsSection.getKeys(false)) {
                UUID follower = UUID.fromString(key);
                Set<UUID> targets = followsSection.getStringList(key).stream()
                        .map(UUID::fromString)
                        .collect(Collectors.toCollection(HashSet::new));
                follows.put(follower, targets);
            }
        }

        ConfigurationSection namesSection = yaml.getConfigurationSection("names");
        if (namesSection != null) {
            for (String key : namesSection.getKeys(false)) {
                playerNames.put(UUID.fromString(key), namesSection.getString(key));
            }
        }
    }

    public void save() {
        storageFile.getParentFile().mkdirs();

        YamlConfiguration yaml = new YamlConfiguration();

        for (Map.Entry<UUID, Set<UUID>> entry : follows.entrySet()) {
            List<String> uuidStrings = entry.getValue().stream()
                    .map(UUID::toString)
                    .collect(Collectors.toList());
            yaml.set("follows." + entry.getKey(), uuidStrings);
        }

        for (Map.Entry<UUID, String> entry : playerNames.entrySet()) {
            yaml.set("names." + entry.getKey(), entry.getValue());
        }

        try {
            yaml.save(storageFile);
        } catch (IOException e) {
            logger.severe("Не удалось сохранить follows.yml: " + e.getMessage());
        }
    }

    public void addFollow(UUID follower, UUID target, String targetName) {
        follows.computeIfAbsent(follower, k -> new HashSet<>()).add(target);
        playerNames.put(target, targetName);
        save();
    }

    public boolean removeFollow(UUID follower, UUID target) {
        Set<UUID> targets = follows.get(follower);
        if (targets == null || !targets.remove(target)) {
            return false;
        }
        save();
        return true;
    }

    public void clearFollows(UUID follower) {
        follows.remove(follower);
        save();
    }

    public Set<UUID> getFollows(UUID follower) {
        return Collections.unmodifiableSet(follows.getOrDefault(follower, Collections.emptySet()));
    }

    public int getFollowCount(UUID follower) {
        return follows.getOrDefault(follower, Collections.emptySet()).size();
    }

    public boolean isFollowing(UUID follower, UUID target) {
        Set<UUID> targets = follows.get(follower);
        return targets != null && targets.contains(target);
    }

    public String getStoredName(UUID uuid) {
        return playerNames.getOrDefault(uuid, "Неизвестно");
    }

    public void updateName(UUID uuid, String name) {
        playerNames.put(uuid, name);
    }
}
