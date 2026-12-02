package dev.RatFjc.ImperiumCore.extras.configure;

import dev.RatFjc.ImperiumCore.ConfigurationSaver;

/**
 * Intended for {@link ConfigurationSaver} implementations. Represents a configuration
 * that can be safely reloaded.
 */
public interface Reloadable {

    void reload();
}
