package ru.nedan.neverbuy.mod;

import net.minecraft.client.MinecraftClient;
import org.apache.logging.log4j.util.StackLocatorUtil;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.mod.connection.ConnectionMod;
import ru.nedan.neverbuy.mod.telegram.Polling;
import ru.nedan.neverbuy.util.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Comment("Регистр модов чтобы не прописывать всё в основных классах")
public class ModRegistry {
    private static final List<Mod> MODS = new ArrayList<>();

    @Comment("Конфигурация для отключения некоторых модификаций")
    private static final Configuration MOD_CONFIGURATION = Configuration.readFile(new File("mods.json"), """
            {
                "telegram": true,
                "connection": true
            }
            """);

    @Comment("Создём отдельный мод для телеграм-бота чтобы не прописывать его в основные классы")
    private static final Polling TELEGRAM_POLLING;

    @Comment("Создаём отдельный мод для подключения к серверу")
    private static final ConnectionMod CONNECTION_MOD;

    static {
        TELEGRAM_POLLING = register(Polling::new);
        CONNECTION_MOD = register(ConnectionMod::new);
    }

    public static Polling telegramPolling() {
        return TELEGRAM_POLLING;
    }

    public static ConnectionMod connectionMod() {
        return CONNECTION_MOD;
    }

    public static void preLoad(MinecraftClient client, NeverBuy clientInstance) {
        _checkCallerClass(NeverBuy.class);

        MODS.forEach(mod -> {
            if (MOD_CONFIGURATION.getBoolean(mod.getName())) {
                mod.preLoad(client, clientInstance);
            }
        });
    }

    public static void postLoad(MinecraftClient client, NeverBuy clientInstance) {
        _checkCallerClass(NeverBuy.class);

        MODS.forEach(mod -> {
            if (MOD_CONFIGURATION.getBoolean(mod.getName())) {
                mod.init(client, clientInstance);
            }
        });
    }

    public static void destroy() {
        _checkCallerClass(NeverBuy.class);

        MODS.forEach(mod -> {
            if (MOD_CONFIGURATION.getBoolean(mod.getName())) {
                mod.destroy();
            }
        });
    }

    private static <T extends Mod> T register(Supplier<T> modSupplier) {
        _checkCallerClass(ModRegistry.class);

        T mod = modSupplier.get();
        MODS.add(mod);
        return mod;
    }

    private static void _checkCallerClass(Class<?> clazz) {
        Class<?> caller = StackLocatorUtil.getCallerClass(3);

        if (clazz != caller) {
            throw new RuntimeException("No access from " + caller);
        }
    }
}
