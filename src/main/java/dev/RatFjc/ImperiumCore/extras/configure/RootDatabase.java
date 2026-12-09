package dev.RatFjc.ImperiumCore.extras.configure;

import dev.RatFjc.ImperiumCore.PluginProvider;
import dev.RatFjc.ImperiumCore.init.PlayerWarps;
import dev.RatFjc.ImperiumCore.utility.LogUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;

/**
 * Represents the skeleton structure of a simple database.
 */
public interface RootDatabase extends PluginProvider {

    /**
     * What type of database is this?
     * @return The type of database
     */
    String type();

    /**
     * Initializes the connection, whether it be remote or local.
     * @return The initialized {@link Connection} instance
     */
    Connection connection();

    /**
     * Initialize the database with some stuff
     */
    void populate();

    /**
     * Close the connection.
     */
    void close();

    /**
     * Checks whether this connection is open.
     * @return True if the connection is open, false otherwise
     */
    default boolean isOpen() {
        boolean open = false;
        try (Connection connection = connection()) {
            if (connection == null) return false;
            open = !connection.isClosed();
        } catch (SQLException e) {
            LogUtil.log("The database is closed!", new PlayerWarps(), Level.WARNING, false);
        }
        return open;
    }

    default void error(Exception exception) {
        LogUtil.log("Something went wrong while attempting an operation in a database: " + exception);
    }
}
