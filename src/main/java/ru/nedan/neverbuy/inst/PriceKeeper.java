package ru.nedan.neverbuy.inst;

import ru.nedan.neverbuy.interfaces.IPriceKeeper;
import ru.nedan.neverbuy.item.Item;

import java.util.HashMap;

public class PriceKeeper implements IPriceKeeper {
    public static PriceKeeper INSTANCE = new PriceKeeper();

    private final HashMap<Item, Integer> PRICES = new HashMap<>();

    @Override
    public void setMaxPrice(Item item, int price) {
        if (has(item)) {
            PRICES.replace(item, price);
            return;
        }

        PRICES.put(item, price);
    }

    @Override
    public int getMaxPrice(Item item) {
        return PRICES.getOrDefault(item, -1);
    }

    @Override
    public boolean has(Item item) {
        return PRICES.containsKey(item);
    }

    @Override
    public void remove(Item item) {
        PRICES.remove(item);
    }

    @Override
    public void clear() {
        PRICES.clear();
    }
}
