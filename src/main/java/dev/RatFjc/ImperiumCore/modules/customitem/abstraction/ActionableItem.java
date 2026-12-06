package dev.RatFjc.ImperiumCore.modules.customitem.abstraction;

import dev.RatFjc.ImperiumCore.modules.customitem.AbstractItem;

import java.util.function.Consumer;

public interface ActionableItem {

    <M extends AbstractItem> void apply(M item, Consumer<M> fn);
}
