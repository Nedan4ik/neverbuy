package ru.nedan.neverbuy.interfaces;

import ru.nedan.neverbuy.item.Item;

public interface IPriceKeeper {

    void setMaxPrice(Item item, int price);

    int getMaxPrice(Item item);

    boolean has(Item item);

    void remove(Item item);

    void clear();
}