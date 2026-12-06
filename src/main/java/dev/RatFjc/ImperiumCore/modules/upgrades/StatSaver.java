package dev.RatFjc.ImperiumCore.modules.upgrades;

import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class StatSaver implements PersistentDataType<byte[], UpgradeStat> {
    @Override
    public @NotNull Class<byte[]> getPrimitiveType() {
        return byte[].class;
    }

    @Override
    public @NotNull Class<UpgradeStat> getComplexType() {
        return UpgradeStat.class;
    }

    @Override
    public byte @NonNull [] toPrimitive(@NonNull UpgradeStat complex, @NotNull PersistentDataAdapterContext context) {
        return complex.toByteArray();
    }

    @Override
    public @NonNull UpgradeStat fromPrimitive(byte @NonNull [] primitive, @NotNull PersistentDataAdapterContext context) {
        return UpgradeStat.fromByteArray(primitive);
    }
}
