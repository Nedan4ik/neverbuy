package ru.nedan.neverbuy.inst.spookytime;

import net.minecraft.item.ItemStack;
import ru.nedan.neverbuy.item.Item;

public record FocusItem(ItemStack stack, Item item) {
    public static FocusItem EMPTY = new FocusItem(ItemStack.EMPTY, null);

    public boolean isEmpty() {
        return stack.isEmpty() || item == null;
    }
}
