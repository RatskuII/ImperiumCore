package dev.RatFjc.ImperiumCore.modules.customitem;

import dev.RatFjc.ImperiumCore.extras.configure.AbstractBuilder;
import dev.RatFjc.ImperiumCore.extras.multithreading.Threader;
import dev.RatFjc.ImperiumCore.modules.customitem.abstraction.RestrictedItem;
import net.kyori.adventure.text.Component;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class CustomItemBuilder extends AbstractBuilder<AbstractItem> {

    private AbstractItem abstractItem = AbstractItem.empty();
    private ItemStack itemStack = abstractItem.itemStack();
    private final ItemMeta meta = itemStack.getItemMeta();

    public CustomItemBuilder() {}

    public CustomItemBuilder(AbstractItem abstractItem) {
        this.abstractItem = abstractItem;
    }

    public CustomItemBuilder(ItemStack input) {
        this.itemStack = input;
    }

    public CustomItemBuilder name(Component name) {
        meta.displayName(name);
        return this;
    }

    public CustomItemBuilder enchant(Enchantment enchantment, int level) {
        if (level > 10) throw new IllegalArgumentException("Enchant level > 10. No enchant needs to exceed that number.");
        meta.addEnchant(enchantment, level, true);
        return this;
    }

    public CustomItemBuilder whenEquipped(Attribute attribute, AttributeModifier modifier) {
        var modifiers = meta.getAttributeModifiers(attribute);
        if (modifiers == null) return this;

        if (!modifiers.contains(modifier)) meta.addAttributeModifier(attribute, modifier);
        return this;
    }

    public CustomItemBuilder whenEquipped(String... permissions) {
        if (!(abstractItem instanceof RestrictedItem restrictedItem)) return this;
        for (String permission : permissions) {
            restrictedItem.permission(permission);
        }
        return this;
    }

    @Override
    protected final AbstractItem out() {
        return null;
    }
}
