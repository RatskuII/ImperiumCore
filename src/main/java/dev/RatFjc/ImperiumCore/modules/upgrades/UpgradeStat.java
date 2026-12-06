package dev.RatFjc.ImperiumCore.modules.upgrades;

import dev.RatFjc.ImperiumCore.Keys;
import dev.RatFjc.ImperiumCore.PluginProvider;
import dev.RatFjc.ImperiumCore.init.Upgrades;
import dev.RatFjc.ImperiumCore.utility.BukkitUtil;
import dev.RatFjc.ImperiumCore.utility.DataUtil;
import dev.RatFjc.ImperiumCore.utility.LogUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.jetbrains.annotations.NotNull;

import java.io.*;

/**
 * Represents a stat that can be upgraded. One thing to note is that there is technically no limit enforced on
 * the amount of times a stat can be upgraded. This is on purpose, as eventually the experience cost will be
 * so high that it is no longer feasible to upgrade the stat. Or at the very least, it should be enough of a slowdown
 * to prevent any serious problems.
 */
public class UpgradeStat implements PluginProvider {

    private final Attribute attribute;
    private final String name;

    private int level;

    public UpgradeStat(Attribute attribute, int level) {
        this.attribute = attribute;
        this.level = level;
        this.name = attribute != null ? attribute.key().value() : "";
    }

    /**
     * The attribute that will receive the upgrade. Yes, these stats are attribute based. No, I will not use potion effects.
     * @return The respective Attribute
     */
    public Attribute getAttribute() {
        return attribute;
    }

    public static UpgradeStat empty() {
        return new UpgradeStat(null, 0);
    }

    /**
     * Gets the current level of this stat. Stats are assigned per player so this shouldn't overlap with anything.
     * @return The current level
     */
    public int getLevel() {
        return level;
    }

    public void levelUp() {
        level++;
    }

    public void levelUp(int levels) {
        level += levels;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Each stat will be represented by its own key, which will be assigned to players as needed. You can obtain such key here.
     * @return A valid, non-null {@link NamespacedKey}
     */
    public @NotNull NamespacedKey key() {
        NamespacedKey root = Keys.UPGRADE;
        String keyRoot = root.getKey();
        return new NamespacedKey(plugin, keyRoot + "-" + name);
    }

    // hopefully this works lol
    public byte[] toByteArray() {
        byte[] stringBytes = name.getBytes();
        byte[] intBytes = new byte[]{(byte) level};

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            DataOutputStream dataStream = new DataOutputStream(out);

            dataStream.writeUTF(name);
            dataStream.writeInt(level);

            return out.toByteArray();
        } catch (IOException exception) {
            LogUtil.debug("Something went wrong while attempting to save this stat: " + exception.getMessage(), new Upgrades());

            // fallback
            return DataUtil.concatenate(stringBytes, intBytes);
        }
    }

    // again, hopefully this works
    public static UpgradeStat fromByteArray(byte[] array) {
        try {
            ByteArrayInputStream in = new ByteArrayInputStream(array);
            DataInputStream dataStream = new DataInputStream(in);

            Attribute attribute = BukkitUtil.fromRegistry(Registry.ATTRIBUTE, new NamespacedKey("minecraft", dataStream.readUTF()));
            int level = dataStream.readInt();

            return new UpgradeStat(attribute, level);
        } catch (IOException e) {
            LogUtil.debug("Something went wrong while attempting to retrieve a stat: " + e.getMessage(), new Upgrades());
            return empty();
        }
    }

    // rebuild the key
    public static NamespacedKey keyFromAttribute(Attribute attribute) {
        if (attribute == null) throw new NullPointerException("Attribute cannot be null here.");
        String name = attribute.key().value();

        String out = Keys.UPGRADE.getKey() + "-" + name;
        return new NamespacedKey(plugin, out);
    }
}
