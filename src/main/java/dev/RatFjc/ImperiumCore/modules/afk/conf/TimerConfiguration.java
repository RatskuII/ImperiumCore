package dev.RatFjc.ImperiumCore.modules.afk.conf;

import dev.RatFjc.ImperiumCore.ConfigurationSaver;
import dev.RatFjc.ImperiumCore.extras.configure.Reloadable;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class TimerConfiguration extends ConfigurationSaver implements Reloadable {

    private static final File file = new File(plugin.getDataFolder(), "afk.yml");

    private static FileConfiguration config = build(file);

    @Override
    public File file() {
        return file;
    }

    @Override
    protected void set() {
        if (config == null) {
            nullFail("Configuration not found.");
            return;
        }

        config.set("allowKick", true);
        config.set("kickTimer", 1800L);
    }

    public static long getKickTimer() {
        if (config == null) {
            nullFail("Configuration not found.");
            return 0;
        }
        return config.getLong("kickTimer", 1800);
    }

    public static boolean isKickAllowed() {
        if (config == null) {
            nullFail("Configuration not found.");
            return true;
        }
        return config.getBoolean("allowKick");
    }

    @Override
    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }
}
