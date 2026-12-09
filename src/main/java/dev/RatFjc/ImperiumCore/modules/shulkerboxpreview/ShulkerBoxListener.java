package dev.RatFjc.ImperiumCore.modules.shulkerboxpreview;

import dev.RatFjc.ImperiumCore.utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public class ShulkerBoxListener implements Listener, InventoryHolder {

    private Inventory dummy;

    @EventHandler
    public void onShulkerClick(InventoryClickEvent event) {
        final String display = "Shulker Box Preview";

        InventoryHolder holder = event.getInventory().getHolder(false);
        // exit if we're already in the dummy inventory
        if (holder instanceof ShulkerBoxListener) event.setCancelled(true);

        // we're not in the inventory yet. check conditions to enter
        else if (event.getClick() == ClickType.RIGHT) {
            ItemStack current = event.getCurrentItem();
            if (current == null) return;

            ItemMeta meta = current.getItemMeta();
            if (meta == null) return;

            if (meta instanceof BlockStateMeta blockStateMeta) {
                if (!(blockStateMeta.getBlockState() instanceof ShulkerBox shulkerBox)) return;

                // this is what the inventory will look like
                this.dummy = Bukkit.createInventory(this, InventoryType.SHULKER_BOX, TextUtil.plainComponent(display));
                this.dummy.setContents(shulkerBox.getInventory().getContents());

                // now we're in the inventory
                if (!(event.getWhoClicked() instanceof Player player)) return;
                player.openInventory(this.dummy);

                Inventory clicked = event.getClickedInventory();
                Inventory top = event.getView().getTopInventory();
                if (clicked != top) return;
                event.setCancelled(true);
            }
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.dummy;
    }
}
