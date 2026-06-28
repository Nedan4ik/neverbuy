package ru.nedan.neverbuy.interfaces;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public interface IPlayerContext {

    int balance();

    void setBalance(int balance);

    void sendChat(String msg);

    void debugChat(Text msg);

    void closeScreen();

    Screen currentScreen();

    PlayerEntity player();

    PlayerInventory inventory();

    ClientPlayerInteractionManager controller();

    default void clickSlot(int slot) {
        if (currentScreen() instanceof HandledScreen<?> handledScreen) {
            controller().clickSlot(handledScreen.getScreenHandler().syncId, slot, 0, SlotActionType.QUICK_MOVE, player());
        }
    }

}
