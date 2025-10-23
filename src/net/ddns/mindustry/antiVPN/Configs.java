package net.ddns.mindustry.antiVPN;

import mindustry.net.Administration;

public class Configs {
    static Administration.Config apiToken;
    static Administration.Config enabled;
    static Administration.Config kickHostingIP;

    public static void load() {
        apiToken = new Administration.Config("antiVpnToken", "The token for the IPLocate.io API.",
                "");
        enabled = new Administration.Config("antiVpnEnabled", "Whether the anti-VPN is enabled or " +
                "not.", true);
        kickHostingIP = new Administration.Config("kick-hosting-ip", "Whether IPs marked as being for a hosting " +
                "service are kicked or not.", true);
    }
}
