package dev.RatFjc.ImperiumCore.modules.friendsapi;

import dev.RatFjc.ImperiumCore.Keys;
import dev.RatFjc.ImperiumCore.extras.configure.ListType;
import dev.RatFjc.ImperiumCore.init.FriendsAPI;
import dev.RatFjc.ImperiumCore.modules.friendsapi.data.FriendHolder;
import dev.RatFjc.ImperiumCore.utility.DataUtil;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * A wrapper class that contains a player and an associated list of friends.
 * @see Friend
 */
public record User(OfflinePlayer player) implements Audience {

    public static User fromName(String name) {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        return new User(offlinePlayer);
    }

    public static User fromUUID(UUID uuid) {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        return new User(offlinePlayer);
    }

    /**
     * Gets the UUID of this user.
     * @return A non-null UUID
     */
    public UUID uuid() {
        return this.player.getUniqueId();
    }

    /**
     * Gets the name of this user.
     * @return The user's name, or an empty string if the user isn't initialized
     */
    public String name() {
        if (this.player.getName() == null) return "";
        return this.player.getName();
    }

    public @Nullable Player asPlayer() {
        return this.player.getPlayer();
    }

    /**
     * Gets a mutable container for this user.
     * @return A valid {@link PersistentDataContainer}, or null if the user is offline or not initialized.
     */
    public @Nullable PersistentDataContainer container() {
        Player onlinePlayer = this.player().getPlayer();
        if (onlinePlayer == null) return null;

        return onlinePlayer.getPersistentDataContainer();
    }

    public @NotNull CompletableFuture<List<UUID>> getFriends() {
        return CompletableFuture.supplyAsync(() -> {
            FriendHolder holder = FriendsAPI.friendHolder();
            return holder.friends(this).stream()
                    .filter(Objects::nonNull)
                    .map(User::uuid)
                    .toList();
        });
    }

    /**
     * Sends a system chat message to this {@link User}. Will silently fail if
     * the user is offline or otherwise unavailable.
     * @param message a message
     */
    @Override
    public void sendMessage(@NotNull Component message) {
        Player player = asPlayer();
        if (player != null) player.sendMessage(message);
    }

    public boolean equals(User user) {
        return user != null && this.uuid().equals(user.uuid());
    }
}
