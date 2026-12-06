package dev.RatFjc.ImperiumCore.modules.upgrades;

import dev.RatFjc.ImperiumCore.init.Upgrades;
import dev.RatFjc.ImperiumCore.utility.LogUtil;
import dev.RatFjc.ImperiumCore.utility.PDCUtil;
import dev.RatFjc.ImperiumCore.utility.TextUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * This class is responsible for managing the upgrades for the player.
 */
public class PlayerUpgrades {

    /**
     * Gets the {@link UpgradeStat} instance associated with this player-attribute pair.
     * @param player The player
     * @param attribute The attribute
     * @return A valid, non-null {@link UpgradeStat}
     * @apiNote If no stat is found on the player, the plugin will create a new one.
     */
    public static @NotNull UpgradeStat getStat(Player player, Attribute attribute) {
        NamespacedKey key = UpgradeStat.keyFromAttribute(attribute);
        var result = PDCUtil.get(player, key, new StatSaver());
        if (result == null) {
            LogUtil.debug("Player " + player.getName() + "did not have this stat initialized yet. Doing it now...", new Upgrades());
            result = new UpgradeStat(attribute, 0);
            setStat(player, result);
        }
        return result;
    }

    public static UpgradeStat levelUp(Player player, Attribute attribute) {
        UpgradeStat stat = getStat(player, attribute);
        stat.levelUp();
        setStat(player, stat);
        return stat;
    }

    public static UpgradeStat levelUp(Player player, UpgradeStat stat) {
        stat.levelUp();
        setStat(player, stat);

        TextUtil.sendMessage(player, "Level up successful for stat: " + stat.getAttribute());
        Sound sound = Sound.ENTITY_PLAYER_LEVELUP;
        World world = player.getWorld();
        world.playSound(player, sound, 1, 1);

        return stat;
    }

    public static void setStat(Player player, UpgradeStat stat) {
        PDCUtil.set(player, stat.key(), new StatSaver(), stat);

        double amount = 0;
        for (int i = 0; i < stat.getLevel(); i++) {
            amount += 0.01;
        }
        AttributeModifier modifier = new AttributeModifier(stat.key(), amount, AttributeModifier.Operation.ADD_NUMBER);
        var instance = player.getAttribute(stat.getAttribute());
        if (instance != null) {
            // this is some bs there's gotta be a better way to do this
            if (instance.getModifier(stat.key()) != null) instance.removeModifier(stat.key());
            instance.addModifier(modifier);
        }
    }

    public static int getLevel(Player player, Attribute attribute) {
        UpgradeStat stat = getStat(player, attribute);
        return stat.getLevel();
    }

    // Currently, the plan is to buff the attribute by +0.01 per upgrade. The XP cost will be linear (this may or may not be a bad idea)
    // thought about manually mapping the buff values but that kinda makes it harder than it needs to be
    public static float getBuff(Player player, UpgradeStat upgradeStat) {
        return 0;
    }

    public static int calculateCost(Player player, Attribute attribute) {
        UpgradeStat stat = getStat(player, attribute);
        int cost = 0;
        int interval = switch (attribute.key().value()) {
            case "mining_efficiency" -> 4;
            case "luck" -> 6;
            case "block_interaction_range" -> 90;
            case "attack_damage" -> 36;
            default -> 50;
        };
        for (int i = 0; i < stat.getLevel(); i++) {
            cost += interval;
        }
        return cost;
    }
}
