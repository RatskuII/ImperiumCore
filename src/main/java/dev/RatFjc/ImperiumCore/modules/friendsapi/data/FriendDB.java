package dev.RatFjc.ImperiumCore.modules.friendsapi.data;

import dev.RatFjc.ImperiumCore.extras.configure.RootDatabase;
import dev.RatFjc.ImperiumCore.modules.friendsapi.User;
import dev.RatFjc.ImperiumCore.utility.LogUtil;

import java.util.Collection;

public interface FriendDB extends RootDatabase {

    // GET

    Collection<? extends User> friends(User user);


    // SET

    boolean addFriend(User user, User toAdd);

    boolean removeFriend(User user, User toRemove);

    default void error(Exception exception) {
        LogUtil.log("Something went wrong while attempting to perform an operation on a database: " + exception);
    }
}
