package dev.RatFjc.ImperiumCore.extras.configure;

import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a command that requires a permission to run.
 */
public interface RestrictedCommand {

    String admin = "imperium.*";

    /**
     * Represents the permission that this command requires to run.
     * @return A string that represents the permission
     */
    @NotNull String permission();

    /**
     * Checks if the sender has the authority to run this command.
     * @param sender The command sender
     * @return Whether the sender has appropriate permission
     */
    default boolean hasPermission(CommandSender sender) {
        return sender.hasPermission(permission()) || sender.hasPermission(admin);
    }
}
