package ru.nedan.neverbuy.item.data;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

public record EffectData(StatusEffect effectType, int duration, int amplifier) {

    public static EffectData of(RegistryEntry<StatusEffect> effectType, int duration, int amplifier) {
        return new EffectData(effectType.value(), duration, amplifier);
    }

    public StatusEffectInstance getStatusEffect() {
        return new StatusEffectInstance(RegistryEntry.of(effectType), duration, amplifier);
    }

}
