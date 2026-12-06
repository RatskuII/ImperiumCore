package dev.RatFjc.ImperiumCore.utility;

import dev.RatFjc.ImperiumCore.Utility;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;

import java.util.List;
import java.util.Objects;

public class PlayerUtil extends Utility {

    public static List<Player> getNearbyPlayers(Location location, double radius) {
        return List.copyOf(location.getNearbyPlayers(radius));
    }

    public static List<String> getOnlinePlayerList() {
        return plugin.getServer().getOnlinePlayers().stream()
                .filter(Objects::nonNull)
                .map(obj -> (Player) obj)
                .map(Player::getName)
                .toList();
    }

    public static PersistentDataContainer container(Player player) {
        return player.getPersistentDataContainer();
    }

    // Raw xp, NOT LEVELS!!
    // bukkit is kinda weird
    public static void setPlayerXP(Player player, int amount) {
        player.setExp(0);
        player.setLevel(0);
        player.setTotalExperience(0);

        player.giveExp(amount);
    }
}
