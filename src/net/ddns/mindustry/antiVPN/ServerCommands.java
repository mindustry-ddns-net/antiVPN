package net.ddns.mindustry.antiVPN;

import arc.util.CommandHandler;
import arc.util.Log;
import mindustry.gen.Player;

import static net.ddns.mindustry.antiVPN.Main.ipWhitelist;

public class ServerCommands {
    public static void load(CommandHandler handler) {
        handler.register("whitelist-ip", "<ip>", "Whitelists an IP subnet for the antiVPN.",
                ServerCommands::whitelistIp);
    }

    public static void whitelistIp(String[] args) {
        String ip = args[0];
        ipWhitelist.addIp(ip);
        Log.info("Whitelisted IP @", ip);
    }
}
