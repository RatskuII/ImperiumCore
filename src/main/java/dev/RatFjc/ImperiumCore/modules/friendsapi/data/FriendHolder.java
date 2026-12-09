package dev.RatFjc.ImperiumCore.modules.friendsapi.data;

import dev.RatFjc.ImperiumCore.init.FriendsAPI;
import dev.RatFjc.ImperiumCore.modules.friendsapi.User;
import dev.RatFjc.ImperiumCore.utility.DataUtil;
import dev.RatFjc.ImperiumCore.utility.LogUtil;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;

public class FriendHolder implements FriendDB {

    private Connection connection;

    @Override
    public String type() {
        return "SQLite";
    }

    @Override
    public Connection connection() {
        String url = String.format("jdbc:sqlite:%s/friends.db", plugin.getDataFolder());
        try {
            this.connection = DriverManager.getConnection(url);
        } catch (SQLException exception) {
            error(exception);
            this.connection = null;
        }
        return this.connection;
    }

    @Override
    public void populate() {
        if (!isOpen()) return;

        String table = "CREATE TABLE IF NOT EXISTS friends (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userID TEXT," +
                "friendID TEXT";

        try (PreparedStatement stmt = connection.prepareStatement(table)) {
            stmt.execute();
            int updates = stmt.getUpdateCount();
            LogUtil.log("Table was created with " + updates + " elements affected.", new FriendsAPI(), Level.INFO);
        } catch (SQLException exception) {
            error(exception);
        }
    }

    @Override
    public void close() {
        if (!isOpen()) return;
        try {
            connection.close();
        } catch (SQLException exception) {
            error(exception);
        }
    }

    @Override
    public Collection<? extends User> friends(User user) {
        List<User> friends = new ArrayList<>();
        if (user == null) return friends;
        if (!isOpen()) return friends;

        String sql = "SELECT friendID FROM friends WHERE userID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.uuid().toString());

            ResultSet resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                UUID uuid = DataUtil.stringToUUID(resultSet.getString("friendID"));
                if (uuid == null) continue;

                friends.add(User.fromUUID(uuid));
            }
        } catch (SQLException exception) {
            error(exception);
        }
        return friends;
    }

    @Override
    public boolean addFriend(User user, User toAdd) {
        if (user == null || toAdd == null || !isOpen()) return false;
        if (DataUtil.equalsAny(user.uuid(), toAdd.uuid())) return false;

        int updates = 0;
        String sql = "INSERT INTO friends (userID, friendID) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            stmt.setString(1, user.uuid().toString());
            stmt.setString(2, toAdd.uuid().toString());
            updates += stmt.executeUpdate();

            stmt.setString(1, toAdd.uuid().toString());
            stmt.setString(2, user.uuid().toString());
            updates += stmt.executeUpdate();

            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            error(e);
            return false;
        }
        LogUtil.log("Operation successful with " + updates + " elements affected.");

        return updates > 0;
    }

    @Override
    public boolean removeFriend(User user, User toRemove) {
        if (user == null || toRemove == null || !isOpen()) return false;

        int updates = 0;
        String sql = "DELETE FROM friends WHERE (userID = ? AND friendID = ?) OR (userID = ? AND friendID = ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.uuid().toString());
            stmt.setString(2, toRemove.uuid().toString());

            stmt.setString(3, toRemove.uuid().toString());
            stmt.setString(4, user.uuid().toString());

            updates += stmt.executeUpdate();
        } catch (SQLException exception) {
            error(exception);
        }
        return updates > 0;
    }
}
