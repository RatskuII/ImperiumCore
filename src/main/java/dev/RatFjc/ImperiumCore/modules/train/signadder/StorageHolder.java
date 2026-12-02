package dev.RatFjc.ImperiumCore.modules.train.signadder;

import com.bergerkiller.bukkit.tc.actions.MemberActionWaitOccupied;
import com.bergerkiller.bukkit.tc.controller.MinecartGroup;
import com.bergerkiller.bukkit.tc.events.SignActionEvent;
import com.bergerkiller.bukkit.tc.events.SignChangeActionEvent;
import com.bergerkiller.bukkit.tc.signactions.SignAction;
import dev.RatFjc.ImperiumCore.PluginProvider;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class StorageHolder extends SignAction implements PluginProvider {
    @Override
    public boolean match(SignActionEvent info) {
        return info.isType("hold");
    }

    @Override
    public void execute(SignActionEvent info) {
        MinecartGroup train = info.getGroup();
        if (train == null) return;

        int amount = contents(train);
        if (amount <= 0) return;
    }

    @Override
    public boolean build(SignChangeActionEvent event) {
        return false;
    }

    private int contents(MinecartGroup train) {
        List<StorageMinecart> members = new ArrayList<>();
        int total = 0;
        train.forEach(cart -> {
            if (cart.getEntity() instanceof StorageMinecart sm) members.add(sm);
        });
        for (StorageMinecart minecart : members) {
            Inventory inventory = minecart.getInventory();
            ItemStack[] stacks = inventory.getContents();
            for (ItemStack itemStack : stacks) {
                if (itemStack == null) continue;
                total += itemStack.getAmount();
            }
        }
        return total;
    }
}
