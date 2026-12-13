package net.ddns.mindustry.antiVPN;

import arc.struct.ObjectSet;
import arc.util.CommandHandler;
import arc.util.Log;
import io.iplocate.client.model.IPLocateResponse;
import net.ddns.mindustry.antiVPN.config.PrivacyConfig;
import net.ddns.mindustry.antiVPN.config.TomlConfig;

import static net.ddns.mindustry.antiVPN.Events.client;
import static net.ddns.mindustry.antiVPN.Main.ipWhitelist;
import static net.ddns.mindustry.antiVPN.config.TomlConfig.privacyConfig;

public class ServerCommands {
    private enum WhitelistAction {
        ADD,
        REMOVE,
        LIST
    }

    public static void load(CommandHandler handler) {
        handler.register("ip-whitelist", "<add/remove/list> [subnet]", "Add/remove subnets from " +
                        "the whitelist. Also allows you to list all subnets that are whitelisted.",
                ServerCommands::updateWhitelist);

        handler.register("clear-vpn-cache", "Clears the anti-VPN caches.", ServerCommands::clearCaches);
        handler.register("reload-antivpn-config", "Reloads the configuration file for the antiVPN.",
                ServerCommands::reloadConfig);
        handler.register("verify-ip", "<ip>", "Verifies whether an IP conflicts with the configuration. Prints a list of " +
                "conflicts if the IP does conflict with the configuration.", ServerCommands::verify);
    }

    public static void updateWhitelist(String[] args) {
        String actionString = args[0];
        String subnet = "";
        WhitelistAction action;

        try {
            action = WhitelistAction.valueOf(actionString.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            Log.err("Invalid option. See `help ip-whitelist` for additional information.");
            return;
        }

        if (action != WhitelistAction.LIST) {
            if (args.length != 2) {
                Log.err("Not enough parameters. See `help ip-whitelist` for help.");
                return;
            }

            subnet = args[1];
        }

        switch (action) {
            case ADD:
                ipWhitelist.addSubnet(subnet);
                Log.info("Added @ to the subnet whitelist.", subnet);
                return;
            case REMOVE:
                ipWhitelist.removeSubnet(subnet);
                Log.info("Removed all @ subnets from the subnet whitelist.", subnet);
                return;
            case LIST:
                ObjectSet<String> subnets = ipWhitelist.getSubnets();

                Log.info("Whitelisted subnets:");
                for (String value : subnets) {
                    Log.info("\t- @", value);
                }
        }
    }

    public static void clearCaches(String[] args) {
        client.clearCache();
        Log.info("Cleared caches.");
    }

    public static void reloadConfig(String[] args) {
        TomlConfig.load();
        Log.info("Configuration reloaded.");
    }

    public static void verify(String[] args) {
        String ip = args[0];
        IPLocateResponse response = client.lookup(ip);
        PrivacyConfig config = PrivacyConfig.from(response);
        PrivacyConfig overlaps = config.compare(privacyConfig);

        if (overlaps.toMask() == Integer.MIN_VALUE) {
            Log.info("No conflicts found with the IP.");
            return;
        }

        // this is a kind of black magic-ish way of doing this. Hopefully this never needs to be modified. If it does,
        // make sure you map the overlapValues array to the overlapStrings array. You do not want to know what happens
        // if you don't.
        boolean[] overlapValues = {overlaps.abuser, overlaps.hosting, overlaps.icloudRelay, overlaps.proxy,
                overlaps.tor, overlaps.vpn, overlaps.hostingAsn};
        String[] overlapStrings = {"marked as an abuser", "for hosting", "for an ICloud Relay", "for a proxy",
                "used for Tor", "for a VPN", "an IP block used for hosting"};

        Log.info("@ is:", ip);

        for (int i = 0; i < overlapValues.length; i++) {
            if (!overlapValues[i]) {
                continue;
            }

            Log.info("\t- @", overlapStrings[i]);
        }
    }
}
