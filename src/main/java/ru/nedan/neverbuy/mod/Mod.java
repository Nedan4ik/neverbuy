package ru.nedan.neverbuy.mod;

import net.minecraft.client.MinecraftClient;
import ru.nedan.neverbuy.NeverBuy;

public class Mod {
    private final String name;
    private boolean init;

    public Mod(String name) {
        this.name = name;
    }

    public void preLoad(MinecraftClient client, NeverBuy clientInstance) {
        init = true;
    }

    public void init(MinecraftClient client, NeverBuy clientInstance) {
        init = true;
    }

    public void destroy() {
    }

    public String getName() {
        return name;
    }

    public boolean hasInit() {
        return init;
    }

    protected void _debug(String s) {
        if (NeverBuy.clientInstance().debugMode()) {
            System.out.println(s);
        }
    }

    protected void _debug(Throwable th) {
        if (NeverBuy.clientInstance().debugMode()) {
            th.printStackTrace(System.err);
        }
    }
}
