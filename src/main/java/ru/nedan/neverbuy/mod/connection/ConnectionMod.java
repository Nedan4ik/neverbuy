package ru.nedan.neverbuy.mod.connection;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.inst.PriceKeeper;
import ru.nedan.neverbuy.interfaces.IPlayerContext;
import ru.nedan.neverbuy.item.Item;
import ru.nedan.neverbuy.item.Items;
import ru.nedan.neverbuy.mod.Mod;
import ru.nedan.neverbuy.mod.connection.packet.Packet;
import ru.nedan.neverbuy.util.Configuration;

import java.security.MessageDigest;

@Comment("Основной класс для работы подключения к серверу")
public class ConnectionMod extends Mod {

    public ConnectionMod() {
        super("connection");
    }

    private Connection connection;

    @Override
    public void preLoad(MinecraftClient client, NeverBuy clientInstance) {
        super.preLoad(client, clientInstance);

        connection = new Connection("ws://5.83.140.203:25932");

        connection.addListener(
                packet -> client.execute(() -> {
                    String action = packet.action();
                    IPlayerContext playerContext = clientInstance.playerContext();

                    switch (action.toLowerCase()) {
                        case "error": {
                            playerContext.debugChat(Text.literal("").append(Text.literal("Ошибка! ").formatted(Formatting.RED)).append(packet.getString("message")));
                            break;
                        }
                        case "irc": {
                            playerContext.debugChat(Text.literal(packet.getString("message")));
                            break;
                        }
                        case "saveconfig": {
                            String key = packet.getString("message");
                            playerContext.debugChat(Text.literal("Конфиг успешно сохранён! Ключ: " + key + " (скопирован)"));
                            client.keyboard.setClipboard(key);

                            break;
                        }
                        case "getconfig": {
                            String data = packet.getString("message");
                            Configuration configuration = Configuration.fromString(data);
                            PriceKeeper keeper = PriceKeeper.INSTANCE;

                            for (String key : configuration.values().keySet()) {
                                long object = configuration.getLong(key);

                                Item item = Items.byName(key);
                                if (item != null) {
                                    keeper.setMaxPrice(item, (int) object);
                                }
                            }

                            playerContext.debugChat(Text.literal("Конфиг успешно загружен!"));

                            break;
                        }

                        default: break;

                    }
                })
        );
    }

    @Override
    public void init(MinecraftClient client, NeverBuy clientInstance) {
        super.init(client, clientInstance);

        try {
            connection.connect();

            _logIn();
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }
    }

    @Override
    public void destroy() {
        connection.disconnect();
    }

    public void sendPacket(Packet packet) {
        if (!hasInit()) {
            _debug("Мод connection не был запущен.");
            return;
        }

        connection.sendPacket(packet);
    }

    private void _logIn() {
        connection.sendPacket(new Packet("auth")
                .writeString("hwid", getHWID())
                .writeString("version", NeverBuy.versionInfo().version())
                .writeString("type", "spookybuy"));
    }

    public String getHWID() {
        try{
            String toEncrypt =  System.getenv("COMPUTERNAME") + System.getProperty("user.name") + System.getenv("PROCESSOR_IDENTIFIER") + System.getenv("PROCESSOR_LEVEL");
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(toEncrypt.getBytes());
            StringBuilder hexString = new StringBuilder();

            byte[] byteData = md.digest();

            for (byte aByteData : byteData) {
                String hex = Integer.toHexString(0xff & aByteData);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            e.printStackTrace(System.err);
            return "Error";
        }
    }
}
