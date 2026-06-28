package ru.nedan.neverbuy.util;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import ru.nedan.neverbuy.item.Items;
import ru.nedan.neverbuy.mod.ModRegistry;
import ru.nedan.neverbuy.mod.connection.ConnectionMod;
import ru.nedan.neverbuy.mod.connection.packet.Packet;

import java.util.HashMap;

public class CommandManager {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            ConnectionMod connectionMod = ModRegistry.connectionMod();

            if (connectionMod.hasInit()) {
                dispatcher.register(
                        ClientCommandManager.literal("cloud")
                                .then(
                                        ClientCommandManager.literal("save")
                                                .executes(ctx -> {
                                                    Configuration configuration = Configuration.fromMap(Items.itemPrices());

                                                    connectionMod.sendPacket(new Packet("saveConfig")
                                                            .writeString("hwid", connectionMod.getHWID())
                                                            .writeString("data", configuration.toString())
                                                            .writeString("mc_version", "1.21.11"));

                                                    return 1;
                                                })
                                )
                                .then(
                                        ClientCommandManager.literal("load")
                                                .then(
                                                        ClientCommandManager.argument("key", StringArgumentType.string())
                                                                .executes(ctx -> {
                                                                    String key = StringArgumentType.getString(ctx, "key");

                                                                    connectionMod.sendPacket(new Packet("readConfig")
                                                                            .writeString("key", key)
                                                                            .writeString("mc_version", "1.21.11")
                                                                            .writeString("hwid", connectionMod.getHWID()));

                                                                    return 1;
                                                                })
                                                )
                                )
                );

                dispatcher.register(
                        ClientCommandManager.literal("irc")
                                .then(
                                        ClientCommandManager.argument("message", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    String message = StringArgumentType.getString(ctx, "message");

                                                    connectionMod.sendPacket(new Packet("irc")
                                                            .writeString("data", message)
                                                            .writeString("mc_version", "1.21.11")
                                                            .writeString("hwid", connectionMod.getHWID()));

                                                    return 1;
                                                })
                                )
                );
            }
        });
    }
}