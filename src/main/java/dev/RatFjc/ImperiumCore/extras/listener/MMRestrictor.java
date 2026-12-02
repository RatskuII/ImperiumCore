package dev.RatFjc.ImperiumCore.extras.listener;

import dev.RatFjc.ImperiumCore.extras.hooks.MythicHook;
import dev.RatFjc.ImperiumCore.utility.DataUtil;
import dev.RatFjc.ImperiumCore.utility.LogUtil;
import dev.RatFjc.ImperiumCore.utility.TextUtil;
import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.adapters.AbstractWorld;
import io.lumine.mythic.bukkit.events.MythicMobEggEvent;
import io.lumine.mythic.bukkit.events.MythicMobPreSpawnEvent;
import io.lumine.mythic.core.mobs.ActiveMob;
import org.bukkit.*;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.logging.Level;

public class MMRestrictor implements Listener {

    private final String permission = "imperium.extra.no-boss";

    @EventHandler
    public void onEggClick(InventoryClickEvent event) {
        HumanEntity entity = event.getWhoClicked();
        if (!(entity instanceof Player player)) return;

        ItemStack itemStack = event.getCursor();
        InventoryType inventoryType = event.getInventory().getType();

        if (itemStack.getType() != Material.PIG_SPAWN_EGG) return;
        if (!DataUtil.equalsAny(inventoryType, InventoryType.CRAFTING, InventoryType.PLAYER)) return;

        if (player.hasPermission(permission)) {
            event.setCancelled(true);
            TextUtil.sendMessage(player, "You are currently not allowed to use this item.");
        }
    }

    @EventHandler
    public void onEggUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();

        if (itemStack == null) return;
        if (itemStack.getType() != Material.PIG_SPAWN_EGG) return;

        if (player.hasPermission(permission)) {
            event.setCancelled(true);
            event.setUseItemInHand(Event.Result.DENY);
            TextUtil.sendMessage(player, "You are currently not allowed to use this item.");
        }
    }

    // hopefully this is the right event and im not wasting my time on something meaningless
    @EventHandler
    public void onBossSpawn(MythicMobEggEvent event) {
        if (!MythicHook.enabled()) return;
        AbstractLocation location = event.getLocation();
        AbstractWorld world = location.getWorld();
        World actualWorld = Bukkit.getWorld(world.getUniqueId());
        if (actualWorld == null) {
            LogUtil.log("Bad world UUID, exiting...", null, Level.WARNING, true);
            return;
        }

        // Warning limit: this event will return the egg
        Collection<ActiveMob> activeMobs = MythicHook.mythicMobManager.getActiveMobs();
        if (activeMobs.size() > 28) event.setCancelled(true);

        Location location1 = new Location(actualWorld, location.getX(), location.getY(), location.getZ());
        Collection<Player> nearbyPlayers = actualWorld.getNearbyPlayers(location1, 30);

        for (Player player : nearbyPlayers) {
            if (player.hasPermission(permission)) {
                event.setCancelled(true);
                TextUtil.sendMessage(nearbyPlayers, "A boss spawning event was cancelled due to a nearby player being restricted from spawning bosses.",
                        "Please have that player move away and then try again.");
                break;
            }
        }
    }

    // Hard limit: this event will NOT return the egg
    @EventHandler
    public void globalLimit(MythicMobPreSpawnEvent event) {
        if (!MythicHook.enabled()) return;

        Collection<ActiveMob> activeMobs = MythicHook.mythicMobManager.getActiveMobs();
        if (activeMobs.size() > 48) event.setCancelled(true);
    }
}
