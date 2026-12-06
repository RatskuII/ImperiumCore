package dev.RatFjc.ImperiumCore.modules.customitem.abstraction;

public interface RestrictedItem {

    String[] permissions();

    void permission(String permission);
}
