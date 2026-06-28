package ru.nedan.neverbuy.item;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import ru.nedan.neverbuy.item.data.AttributeData;
import ru.nedan.neverbuy.item.data.EffectData;
import ru.nedan.neverbuy.item.data.EnchantmentData;

import java.util.*;
import java.util.function.BiPredicate;

public record Item(String name, ItemStack displayStack, net.minecraft.item.Item item, List<String> tooltip, List<AttributeData> attributes, List<EffectData> effects, List<EnchantmentData> enchantments, List<Pair<String, String>> tags) {

    public static BiPredicate<ItemStack, Item> CHECKER = (itemStack, abItem) -> {
        if (itemStack.getItem() != abItem.item) return false;

        MinecraftClient mc = MinecraftClient.getInstance();

        if (!abItem.enchantments.isEmpty()) {
            ItemEnchantmentsComponent component = EnchantmentHelper.getEnchantments(itemStack);
            Set<RegistryEntry<Enchantment>> set = component.getEnchantments();

            boolean found = abItem.enchantments.stream().allMatch(key -> set.stream().anyMatch(entry -> entry.matchesKey(key.enchantment()) && component.getLevel(entry) == key.level()));

            if (!found) return false;
        }

        if (!abItem.attributes.isEmpty()) {
            AttributeModifiersComponent component = itemStack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);

            if (component == null) return false;

            List<AttributeModifiersComponent.Entry> entries = component.modifiers();

            boolean attrMatch = abItem.attributes.stream().allMatch(key ->
                    entries.stream().anyMatch(entry ->
                            key.attribute().value() == entry.attribute().value()
                                    && key.value() == entry.modifier().value()
                                    && key.operation() == entry.modifier().operation()
                    )
            );

            if (!attrMatch) return false;
        }

        if (!abItem.tooltip.isEmpty()) {
            List<String> tooltipData = itemStack.getTooltip(net.minecraft.item.Item.TooltipContext.DEFAULT, mc.player, TooltipType.BASIC)
                    .stream()
                    .map(t -> Formatting.strip(t.getString()))
                    .toList();

            boolean tooltipMatch = abItem.tooltip.stream().allMatch(str -> tooltipData.stream().anyMatch(str::equalsIgnoreCase));

            if (!tooltipMatch) return false;
        }

        if (!abItem.effects.isEmpty()) {
            PotionContentsComponent component = itemStack.get(DataComponentTypes.POTION_CONTENTS);
            if (component == null) return false;

            boolean matches = abItem.effects.stream().allMatch(expected ->
            {
                final boolean[] found = {false};

                component.forEachEffect(actual -> {
                    if (actual.getEffectType().value() == expected.effectType()
                            && actual.getDuration() == expected.duration()
                            && actual.getAmplifier() == expected.amplifier()) {
                        found[0] = true;
                    }
                }, 1);

                return found[0];
            });

            if (!matches) return false;
        }

        if (!abItem.tags.isEmpty()) {
            NbtComponent component = itemStack.get(DataComponentTypes.CUSTOM_DATA);

            if (component == null) return false;

            Optional<NbtCompound> compound1 = component.copyNbt().getCompound("PublicBukkitValues");
            if (compound1.isEmpty()) return false;

            NbtCompound compound = compound1.get();

            return abItem.tags.stream().allMatch(pair -> compound.contains(pair.getLeft()) && compound.get(pair.getLeft()).asString().get().equalsIgnoreCase(pair.getRight()));
        }

        return true;
    };

    @Override
    public ItemStack displayStack() {
        if (displayStack == ItemStack.EMPTY) return item.getDefaultStack();

        return displayStack;
    }

    public static class Builder {
        private String name;
        private ItemStack displayStack = ItemStack.EMPTY;
        private net.minecraft.item.Item item;

        private final List<String> tooltip = new ArrayList<>();
        private final List<AttributeData> attributes = new ArrayList<>();
        private final List<EffectData> effects = new ArrayList<>();
        private final List<EnchantmentData> enchantments = new ArrayList<>();
        private final List<Pair<String, String>> tags = new ArrayList<>();

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setItem(net.minecraft.item.Item item) {
            this.item = item;
            return this;
        }

        public Builder setDisplayStack(ItemStack stack) {
            this.displayStack = stack;
            return this;
        }

        public Builder addTooltip(String... strings) {
            tooltip.addAll(Arrays.asList(strings));
            return this;
        }

        public Builder addAttributes(AttributeData... attributes) {
            this.attributes.addAll(Arrays.asList(attributes));
            return this;
        }

        public Builder addEffects(EffectData... effects) {
            this.effects.addAll(Arrays.asList(effects));
            return this;
        }

        @SafeVarargs
        public final Builder addTags(Pair<String, String>... pairs) {
            this.tags.addAll(Arrays.asList(pairs));
            return this;
        }

        public Builder addEnchantments(EnchantmentData... enchantments) {
            this.enchantments.addAll(Arrays.asList(enchantments));
            return this;
        }

        public Item build() {
            if (item == null) throw new IllegalArgumentException("No item in Builder");
            if (name == null || name.isEmpty()) throw new IllegalArgumentException("No name in Builder");

            return new Item(name, displayStack, item, tooltip, attributes, effects, enchantments, tags);
        }
    }
}
