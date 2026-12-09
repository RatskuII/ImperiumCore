package dev.RatFjc.ImperiumCore.init;

import dev.RatFjc.ImperiumCore.ImperiumCore;
import dev.RatFjc.ImperiumCore.Module;
import dev.RatFjc.ImperiumCore.extras.configure.mod.AsyncModule;
import dev.RatFjc.ImperiumCore.extras.configure.mod.DatabaseModule;
import dev.RatFjc.ImperiumCore.modules.friendsapi.data.FriendHolder;
import dev.RatFjc.ImperiumCore.modules.friendsapi.requestsManager.FriendRequestCommand;
import dev.RatFjc.ImperiumCore.utility.BukkitUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FriendsAPI extends Module implements AsyncModule<ExecutorService>, DatabaseModule {

    private static final ExecutorService service = Executors.newSingleThreadExecutor();
    private static FriendHolder friendHolder;

    @Override
    public String name() {
        return "FriendsAPI";
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    protected void load(ImperiumCore instance) {
        BukkitUtil.registerCommand(new FriendRequestCommand(), "friend");

        friendHolder = new FriendHolder();
    }

    @Override
    public Module module() {
        return this;
    }

    @Override
    public ExecutorService worker() {
        return service;
    }

    public static Executor executor() {
        return service;
    }

    @Override
    public boolean start() {
        try (Connection connection = friendHolder.connection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException exception) {
            friendHolder.error(exception);
        }
        return false;
    }

    @Override
    public boolean stop() {
        try (Connection connection = friendHolder.connection()) {
            connection.close();
            return connection.isClosed();
        } catch (SQLException exception) {
            friendHolder.error(exception);
        }
        return false;
    }

    public static FriendHolder friendHolder() {
        return friendHolder;
    }
}
