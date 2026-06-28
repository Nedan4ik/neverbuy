package ru.nedan.neverbuy.item.data;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;

public record AttributeData(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier.Operation operation, double value) {

    public static AttributeData of(RegistryEntry<EntityAttribute> attribute, double value, EntityAttributeModifier.Operation type) {
        return new AttributeData(attribute, type, value);
    }

}
