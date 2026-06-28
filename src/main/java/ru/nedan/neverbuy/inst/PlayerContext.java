package ru.nedan.neverbuy.inst;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.interfaces.IPlayerContext;

public class PlayerContext implements IPlayerContext {
    private final MinecraftClient client;

    public PlayerContext(MinecraftClient client) {
        this.client = client;
    }

    private int balance;

    @Override
    public int balance() {
        return balance;
    }

    @Override
    public void setBalance(int balance) {
        this.balance = balance;
    }

    @Override
    public void sendChat(String msg) {
        assert client.player != null;

        if (msg.startsWith("/")) {
            client.player.networkHandler.sendChatCommand(msg.substring(1));
        } else {
            client.player.networkHandler.sendChatMessage(msg);
        }
    }

    @Override
    public void debugChat(Text msg) {
        assert client.player != null;

        MutableText out = NeverBuy.gradient()
                .append(Text.literal(" -> ").formatted(Formatting.RED))
                .append(msg);

        client.player.sendMessage(out, false);
    }

    @Override
    public void closeScreen() {
        assert client.player != null;

        client.player.closeHandledScreen();
    }

    @Override
    public Screen currentScreen() {
        return client.currentScreen;
    }

    @Override
    public PlayerEntity player() {
        assert client.player != null;

        return client.player;
    }

    @Override
    public PlayerInventory inventory() {
        assert client.player != null;

        return client.player.getInventory();
    }

    @Override
    public ClientPlayerInteractionManager controller() {
        assert client.interactionManager != null;

        return client.interactionManager;
    }
}
