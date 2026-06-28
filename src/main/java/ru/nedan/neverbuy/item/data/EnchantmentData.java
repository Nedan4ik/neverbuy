package ru.nedan.neverbuy.item.data;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import org.jetbrains.annotations.NotNull;

public record EnchantmentData(RegistryKey<Enchantment> enchantment, int level) {

    public static EnchantmentData of(RegistryKey<Enchantment> enchantment, int level) {
        return new EnchantmentData(enchantment, level);
    }

    @Override
    public @NotNull String toString() {
        return "EnchantmentData{" +
                "enchantment='" + enchantment + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}
