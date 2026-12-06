package dev.RatFjc.ImperiumCore.modules.upgrades;

import dev.RatFjc.ImperiumCore.extras.configure.CommandInterface;
import dev.RatFjc.ImperiumCore.utility.PlayerUtil;
import dev.RatFjc.ImperiumCore.utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class UpgradesGUI implements InventoryHolder {

    private Inventory inventory;

    protected UpgradesGUI() {}

    public void create() {
        this.inventory = Bukkit.createInventory(
                this,
                9,
                Component.text("Upgrades")
        );

        this.inventory.setItem(1, element(Material.WOODEN_PICKAXE, "Break Speed - Tool based"));
        this.inventory.setItem(2, element(Material.ACACIA_LEAVES, "Luck"));
    }

    public void create(Player player) {
        this.inventory = Bukkit.createInventory(
                this,
                9,
                Component.text("Upgrades")
        );

        this.inventory.setItem(1, elementFromStat(player, 1));
        this.inventory.setItem(2, elementFromStat(player, 2));
        this.inventory.setItem(3, elementFromStat(player, 3));
    }

    public void refresh(Player player) {
        this.inventory.setItem(1, elementFromStat(player, 1));
        this.inventory.setItem(2, elementFromStat(player, 2));
        this.inventory.setItem(3, elementFromStat(player, 3));
    }

    // Change the display item depending on stat
    protected ItemStack elementFromStat(Player player, int slot) {
        return switch (slot) {
            case 1 -> {
                String title = "Break Speed - Tool Based";
                UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.MINING_EFFICIENCY);
                int level = stat.getLevel();
                int cost = PlayerUpgrades.calculateCost(player, Attribute.MINING_EFFICIENCY);
                List<String> content = List.of(
                        "This upgrade improves the efficiency of tools.",
                        "",
                        "Cost: " + cost + " XP",
                        "Your level: " + level
                );
                if (level < 50) yield element(Material.WOODEN_PICKAXE, title, content);
                if (level < 100) yield element(Material.STONE_PICKAXE, title, content);
                if (level < 250) yield element(Material.IRON_PICKAXE, title, content);
                if (level < 750) yield element(Material.DIAMOND_PICKAXE, title, content);
                if (level >= 1000) yield element(Material.NETHERITE_PICKAXE, title, content);
                yield element(Material.WOODEN_PICKAXE, "Break Speed - Tool based");
            }
            case 2 -> {
                String title = "Luck";
                UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.LUCK);
                int level = stat.getLevel();
                int cost = PlayerUpgrades.calculateCost(player, Attribute.LUCK);
                List<String> content = List.of(
                        "This upgrade improves your chances for rare drops/events.",
                        "",
                        "Cost: " + cost + " XP",
                        "Your level: " + level
                );
                if (level < 50) yield element(Material.PALE_OAK_LEAVES, title, content);
                if (level < 75) yield element(Material.MANGROVE_LEAVES, title, content);
                if (level < 125) yield element(Material.OAK_LEAVES, title, content);
                if (level < 300) yield element(Material.DARK_OAK_LEAVES, title, content);
                if (level >= 500) yield element(Material.AZALEA_LEAVES, title, content);
                yield element(Material.ACACIA_LEAVES, "Luck");
            }
            case 3 -> {
                String title = "Block Reach";
                UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.BLOCK_INTERACTION_RANGE);
                int level = stat.getLevel();
                int cost = PlayerUpgrades.calculateCost(player, Attribute.BLOCK_INTERACTION_RANGE);
                List<String> content = List.of(
                        "This upgrade increases how far away you can place blocks.",
                        "",
                        "Cost: " + cost + " XP",
                        "Your level: " + level
                );
                if (level < 40) yield element(Material.COAL_BLOCK, title, content);
                if (level < 80) yield element(Material.COPPER_BLOCK, title, content);
                if (level < 160) yield element(Material.IRON_BLOCK, title, content);
                if (level < 320) yield element(Material.GOLD_BLOCK, title, content);
                if (level < 640) yield element(Material.REDSTONE_BLOCK, title, content);
                if (level >= 1000) yield element(Material.DIAMOND_BLOCK, title, content);
                yield element(Material.COAL_BLOCK, title, content);
            }
            default -> element(Material.WOODEN_PICKAXE, "Break Speed - Tool Based");
        };
    }

    private ItemStack element(Material material, String name, List<String> lore) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();

        meta.displayName(Component.text(name));
        List<Component> components = lore.stream()
                        .filter(Objects::nonNull)
                        .map(TextUtil::legacyAmpersand)
                        .toList();
        if (!components.isEmpty()) meta.lore(components);

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    private ItemStack element(Material material, String name) {
        return element(material, name, List.of());
    }

    private ItemStack element(String name) {
        return element(Material.PAPER, name);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.inventory;
    }

    public static class UpgradesCommand extends UpgradesGUI implements CommandExecutor, CommandInterface {

        @Override
        public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
            if (!(sender instanceof Player player)) return playerOnly(sender);

            create(player);
            return player.openInventory(getInventory()) != null;
        }
    }

    public static class UpgradesInventoryListener extends UpgradesGUI implements Listener {

        @EventHandler
        public void onInventoryClick(InventoryClickEvent event) {

            InventoryHolder holder = event.getInventory().getHolder(false);

            if (!(holder instanceof UpgradesGUI gui)) return;
            event.setCancelled(true);

            Inventory clicked = event.getClickedInventory();
            Inventory top = event.getView().getTopInventory();
            if (clicked != top) return;

            HumanEntity human = event.getWhoClicked();
            if (!(human instanceof Player player)) return;

            switch (event.getSlot()) {

                // Break speed
                case 1 -> {
                    UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.MINING_EFFICIENCY);
                    int xpCost = PlayerUpgrades.calculateCost(player, Attribute.MINING_EFFICIENCY);
                    int rawXp = player.getTotalExperience();
                    if (xpCost <= rawXp) {
                        PlayerUtil.setPlayerXP(player, rawXp - xpCost);

                        PlayerUpgrades.levelUp(player, stat);
                        gui.refresh(player);
                    }
                }

                // Luck
                case 2 -> {
                    UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.LUCK);
                    int xpCost = PlayerUpgrades.calculateCost(player, Attribute.LUCK);
                    int rawXp = player.getTotalExperience();
                    if (xpCost <= rawXp) {
                        PlayerUtil.setPlayerXP(player,rawXp - xpCost);

                        PlayerUpgrades.levelUp(player, stat);
                        gui.refresh(player);
                    }
                }

                // Block reach
                case 3 -> {
                    UpgradeStat stat = PlayerUpgrades.getStat(player, Attribute.BLOCK_INTERACTION_RANGE);
                    int xpCost = PlayerUpgrades.calculateCost(player, Attribute.BLOCK_INTERACTION_RANGE);
                    int rawXp = player.getTotalExperience();
                    if (xpCost <= rawXp) {
                        PlayerUtil.setPlayerXP(player, rawXp - xpCost);
                        PlayerUpgrades.levelUp(player, stat);
                        gui.refresh(player);
                    }
                }
            }
        }
    }
}
