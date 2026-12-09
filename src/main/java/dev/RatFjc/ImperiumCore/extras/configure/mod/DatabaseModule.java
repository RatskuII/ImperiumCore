package dev.RatFjc.ImperiumCore.extras.configure.mod;

/**
 * Represents a module that utilizes a database for its operations.
 */
public interface DatabaseModule {

    /**
     * Starts the associated database.
     * @return Whether the database started successfully
     */
    boolean start();

    /**
     * Stops the associated database.
     * @return Whether the stoppage was successful
     */
    boolean stop();
}
