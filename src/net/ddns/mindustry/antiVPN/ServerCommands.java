package net.ddns.mindustry.antiVPN;

import arc.util.CommandHandler;
import arc.util.Log;
import net.ddns.mindustry.antiVPN.config.TomlConfig;

import static net.ddns.mindustry.antiVPN.Events.client;
import static net.ddns.mindustry.antiVPN.Main.ipWhitelist;

public class ServerCommands {
    public static void load(CommandHandler handler) {
        handler.register("whitelist-ip", "<ip>", "Whitelists an IP subnet for the antiVPN.",
                ServerCommands::whitelistIp);
        handler.register("clear-vpn-cache", "Clears the anti-VPN caches.", ServerCommands::clearCaches);
        handler.register("reload-antivpn-config", "Reloads the configuration file for the antiVPN.",
                ServerCommands::reloadConfig);
    }

    public static void whitelistIp(String[] args) {
        String ip = args[0];
        ipWhitelist.addIp(ip);
        Log.info("Whitelisted IP @", ip);
    }

    public static void clearCaches(String[] args) {
        client.clearCache();
    }

    public static void reloadConfig(String[] args) {
        TomlConfig.load();
        Log.info("Configuration reloaded.");
    }
}
