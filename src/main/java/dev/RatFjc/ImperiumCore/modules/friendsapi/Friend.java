package dev.RatFjc.ImperiumCore.modules.friendsapi;

import dev.RatFjc.ImperiumCore.Keys;
import dev.RatFjc.ImperiumCore.extras.pairing.Pair;
import dev.RatFjc.ImperiumCore.extras.configure.ListType;
import dev.RatFjc.ImperiumCore.init.FriendsAPI;
import dev.RatFjc.ImperiumCore.modules.friendsapi.data.FriendHolder;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

/**
 * Utility class that handles the adding, removal, and messaging of friends
 */
public class Friend {

    public static FriendHolder friendHolder = FriendsAPI.friendHolder();

    /**
     * Completes an accepted friend request (both users become friends of each other).
     * @param sender The user who sent the request
     * @param target The user who accepted the request
     * @return Whether the transaction was successful
     * @apiNote This method needs both players to be online, and will return false if either
     * the sender or receiver go offline before this transaction can complete.
     */
    public static CompletableFuture<Boolean> addFriend(User sender, User target) {
        return CompletableFuture.supplyAsync(() -> friendHolder.addFriend(sender, target), FriendsAPI.executor());
    }


    public static CompletableFuture<Boolean> removeFriend(User sender, User target) {
        return CompletableFuture.supplyAsync(() -> friendHolder.removeFriend(sender, target), FriendsAPI.executor());
    }

}
