package ru.nedan.neverbuy.interfaces;

import net.minecraft.item.ItemStack;

public interface IAutoBuy {

    void update();

    void chat(String message);

    void keyPressed(int keyCode);

    void toggle();

    boolean isEnabled();

    void enable();

    void disable();

    default void setEnabled(boolean value) {
        if (value) enable();
        else disable();
    }

    IGuiRenderer guiRenderer();

    IPriceKeeper priceKeeper();

    int parsePrice(ItemStack stack);

    String parseSeller(ItemStack stack);

}
