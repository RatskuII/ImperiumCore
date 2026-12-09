package dev.RatFjc.ImperiumCore;

import dev.RatFjc.ImperiumCore.utility.LogUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.logging.Level;

/**
 * Represents an abstract class that can be inherited as a configuration helper class. The class includes
 * static utility methods like {@link #build(File)} and {@link #save(File, FileConfiguration, Executor)}.
 */
public abstract class ConfigurationSaver implements PluginProvider {

    /**
     * Represents the file that backs this configuration.
     * @return A valid, non-null {@link File}
     */
    public abstract File file();

    /**
     * All {@link ConfigurationSaver} implementations will have this method called when the file is initialized.
     * What should the plugin do?
     */
    protected abstract void set();

    /**
     * Some configurations need to have default values initialized, but we also don't want to overwrite user
     * changes. Not all implementations of {@link ConfigurationSaver} will need to override this method. In such cases,
     * calling it anyway will return null.
     * @return The result of this operation, where SUCCESS indicates no value was previously set and a new one was
     * initialized, PARTIAL indicates a value was already present and no further actions were taken, and FAILURE if
     * there's something wrong with the configuration or the operation fails somehow
     */
    protected Result defaults() {
        return null;
    }

    /**
     * Sets up the file to allow read/writes.
     * @param file The file to target. If the file does not exist, it will be created.
     * @return A new {@link FileConfiguration} that can be accessed for this file, or null if something went wrong.
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    protected static @Nullable FileConfiguration build(File file) {
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
                plugin.saveResource(file.getName(), false);
            } catch (IOException | IllegalArgumentException e) {
                LogUtil.log("An error occurred while trying to load a file: " + e.getMessage(), null, Level.WARNING, false);
                return null;
            }
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    protected static @Nullable FileConfiguration build(String file) {
        File input = new File(plugin.getDataFolder(), file);
        return build(input);
    }

    /**
     * Can be used to indicate that an operation related to this class has failed.
     * @param thrown The error to show when the exception is thrown
     * @return A failed future
     */
    protected static <U> CompletableFuture<U> nullFail(String thrown) {
        return CompletableFuture.failedFuture(new Exception(thrown));
    }

    /**
     * Saves the provided configuration to the specified file.
     * @param file The file to save to
     * @param fileConfiguration The configuration to save
     * @param executor An optional executor for async operation, or null to use any available thread
     * @return A successful future where the config is saved, or a failed future if something went wrong.
     */
    protected static CompletableFuture<Result> save(File file, FileConfiguration fileConfiguration, Executor executor) {
        if (file == null || fileConfiguration == null) return nullFail("File or configuration is missing or corrupt.");
        if (executor == null) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    fileConfiguration.save(file);
                } catch (IOException e) {
                    LogUtil.log("Something went wrong while trying to save a file.", null, Level.SEVERE, false);
                    LogUtil.log(e.getMessage());
                    return Result.FAILURE;
                }
                return Result.SUCCESS;
            });
        }
        return CompletableFuture.supplyAsync(() -> {
            try {
                fileConfiguration.save(file);
            } catch (IOException e) {
                LogUtil.log("Something went wrong while trying to save a file.", null, Level.SEVERE, false);
                LogUtil.log(e.getMessage());
                return Result.FAILURE;
            }
            return Result.SUCCESS;
        }, executor);
    }

    /**
     * Represents the result of a configuration operation. Sometimes a boolean isn't enough to accurately describe
     * a result, so this will just make it easier.
     */
    public enum Result {
        /**
         * The operation completed, but some parts of it were unsuccessful or had a different result than expected.
         */
        PARTIAL,
        /**
         * The operation completed successfully.
         */
        SUCCESS,
        /**
         * The operation failed.
         */
        FAILURE
    }
}
