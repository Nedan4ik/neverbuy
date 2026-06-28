package ru.nedan.neverbuy.mod.connection.packet;

import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.annotation.Structure;

@Comment("Класс в котором собраны все пакеты для ознакомления")
public class Packets {

    @Comment("Пакет для авторизации человека")
    @Structure("""
            {
              "action": "auth",
              "hwid": "<string>", // ID устройтсва
              "version": "<string>" // Версия мода
              "type": "<string>" // Тип мода - automine, spookybuy
            }
            """)
    public static final Packet AUTH_PACKET = Packet.immutable("auth");

    @Comment("Пакет для отправки irc-сообщения на сервер")
    @Structure("""
            {
                "action": "irc",
                "message": "<string>", // Сообщение
                "mc_version": "<string>" // Версия игры
            }
            """)
    public static final Packet IRC_PACKET = Packet.immutable("irc");

    @Comment("Пакет для сохранения конфига на сервере")
    @Structure("""
            {
                "action": "saveConfig",
                "hwid": "<string>", // ID устройства
                "data": "<string>", // Конфиг
                "mc_version": "<string>" // Версия игры
            }
            """)
    public static final Packet SAVE_CONFIG_PACKET = Packet.immutable("saveConfig");

    @Comment("Пакет для получения конфига с сервера")
    @Structure("""
            {
                "action": "readConfig",
                "key": "<string>" // Ключ конфига
                "hwid"> "<string>" // ID устройства
                "mc_version": "<string>" // Версия игры
            }
            """)
    public static final Packet READ_CONFIG_PACKET = Packet.immutable("readConfig");

}
