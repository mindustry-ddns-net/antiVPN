package net.ddns.mindustry.antiVPN;

import mindustry.net.Administration;

import static net.ddns.mindustry.antiVPN.Events.client;

public class Configs {
    static Administration.Config apiToken;
    static Administration.Config enabled;
//    static Administration.Config allowAbusers;

    public static void load() {
        apiToken = new Administration.Config("antiVpnToken", "The token for the IPLocate.io API.",
                "", () -> {
            client.changeToken(apiToken.toString());
        });
        enabled = new Administration.Config("antiVpnEnabled", "Whether the anti-VPN is enabled or " +
                "not.", true);
    }
}
