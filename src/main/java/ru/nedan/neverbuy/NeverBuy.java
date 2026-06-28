package ru.nedan.neverbuy;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.inst.PlayerContext;
import ru.nedan.neverbuy.inst.spookytime.SpookyTime;
import ru.nedan.neverbuy.interfaces.IAutoBuy;
import ru.nedan.neverbuy.interfaces.IPlayerContext;
import ru.nedan.neverbuy.item.Items;
import ru.nedan.neverbuy.mod.ModRegistry;
import ru.nedan.neverbuy.screen.GuiScreen;
import ru.nedan.neverbuy.util.ColorUtility;
import ru.nedan.neverbuy.util.CommandManager;
import ru.nedan.neverbuy.util.VersionInfo;

import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Comment("Главный класс нахуй")
public class NeverBuy implements ModInitializer {
    private static final VersionInfo versionInfo = new VersionInfo(getModVersion(), new String[]{
            "[+] Добавлен Telegram",
            "[+] Добавлены команды /cloud, /irc",
            "[/] Исправлен автобай",
            "Телеграм и подключение к серверу можно отключать в файле mods.json"
    });

    private static NeverBuy clientInstance;
    private static final MinecraftClient client = MinecraftClient.getInstance();

    private static final boolean devBuild;
    private final GuiScreen GUI_SCREEN = new GuiScreen();

    @Comment("Похуй, пока что только для спукитайма будет")
    private IAutoBuy autoBuy;

    @Comment("Для того чтобы не обращаться постоянно к MinecraftClient, вообще это круто")
    private IPlayerContext playerContext;

    @Override
    public void onInitialize() {
        clientInstance = this;

        ModRegistry.preLoad(client, this);

        if (!devBuild) {
            Util.getOperatingSystem().open("https://t.me/neverproduct");
            Util.getOperatingSystem().open("https://discord.com/invite/jZhKPeFUM7");
        }

        autoBuy = new SpookyTime(this, client);

        ModRegistry.postLoad(client, this);

        Runtime.getRuntime()
                .addShutdownHook(new Thread(() -> {
                    // todo ...

                    ModRegistry.destroy();
                }));

        CommandManager.register();
    }

    public void UpdateTick() {
        _checkVersion();

        if (Items.items().isEmpty()) {
            Items.init(client);
        }

        if (client.player != null) {
            if (autoBuy.isEnabled())
                autoBuy.update();
        }
    }

    public void ChatMessage(String msg) {
        if (autoBuy.isEnabled())
            autoBuy.chat(msg);
    }

    public void KeyPressed(int keyCode) {
        if (client.currentScreen != null && !(client.currentScreen instanceof GenericContainerScreen)) return;

        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            guiScreen().setGuiRenderer(autoBuy.guiRenderer());
            client.setScreen(guiScreen());
        } else {
            autoBuy.keyPressed(keyCode);
        }
    }

    public GuiScreen guiScreen() {
        return GUI_SCREEN;
    }

    public IPlayerContext playerContext() {
        if (client.player == null) {
            playerContext = null;
            return null;
        }

        if (playerContext == null) {
            playerContext = new PlayerContext(client);
        }

        return playerContext;
    }

    public static NeverBuy clientInstance() {
        return clientInstance;
    }

    static {
        boolean set = false;

        try {
            Class.forName("net.minecraft.client.MinecraftClient");
            set = true;
        } catch (ClassNotFoundException ignored) {
        }

        devBuild = set;
    }

    private boolean _checked;
    private void _checkVersion() {
        try {
            if (_checked) return;

            _checked = true;
            Path path = Paths.get("version.txt");

            IPlayerContext ctx = playerContext();

            if (!Files.exists(path)) {
                ctx.debugChat(Text.literal("Обновление " + versionInfo.version() + "."));
                ctx.debugChat(Text.literal("Изменения:"));

                for (String string : versionInfo.changeLog()) {
                    ctx.debugChat(Text.literal(string));
                }

                Files.writeString(path, versionInfo.version());
                return;
            }

            String lastVersion = Files.readString(path);
            if (!lastVersion.trim().equalsIgnoreCase(versionInfo.version())) {
                ctx.debugChat(Text.literal("Обновление " + versionInfo.version() + "."));
                ctx.debugChat(Text.literal("Изменения:"));

                for (String string : versionInfo.changeLog()) {
                    ctx.debugChat(Text.literal(string));
                }

                Files.writeString(path, versionInfo.version());
            }
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }
    }

    public boolean debugMode() {
        String jvmArgs = System.getProperty("sun.java.command");
        return devBuild && jvmArgs.contains("-debug");
    }

    public static MutableText gradient() {
        int first = new Color(0x4344D6).getRGB();
        int end = new Color(0x0642C6).getRGB();

        String str = "Never SpookyBuy";
        MutableText text = Text.literal("");
        for (int i = 0; i < str.length(); i++) {
            float progress = ((float) i / str.length() + (System.currentTimeMillis() % 5000) / 5000f) % 1f;

            text.append(Text.literal(String.valueOf(str.charAt(i))).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(ColorUtility.interpolateColor(first, end, progress)))));
        }

        text.append(Text.literal("").formatted(Formatting.RESET));

        return text;
    }

    public static VersionInfo versionInfo() {
        return versionInfo;
    }

    private static String getModVersion() {
        return FabricLoader.getInstance()
                .getModContainer("spookybuy")
                .map((container) -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }
}
