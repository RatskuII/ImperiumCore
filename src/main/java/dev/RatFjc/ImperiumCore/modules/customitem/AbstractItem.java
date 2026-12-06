package dev.RatFjc.ImperiumCore.modules.customitem;

import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public abstract class AbstractItem {

    protected abstract ItemStack itemStack();

    protected abstract Collection<World> worlds();

    public abstract boolean action(Supplier<Boolean> fn);

    public static AbstractItem empty() {
        return new AbstractItem() {
            @Override
            protected ItemStack itemStack() {
                return ItemStack.empty();
            }

            @Override
            protected Collection<World> worlds() {
                return List.of();
            }

            @Override
            public boolean action(Supplier<Boolean> fn) {
                return false;
            }
        };
    }
}
