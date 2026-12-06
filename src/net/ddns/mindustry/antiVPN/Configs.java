package net.ddns.mindustry.antiVPN;

import mindustry.net.Administration;

public class Configs {
    static Administration.Config apiToken;
    static Administration.Config enabled;
//    static Administration.Config allowAbusers;

    public static void load() {
        apiToken = new Administration.Config("antiVpnToken", "The token for the IPLocate.io API.",
                "");
        enabled = new Administration.Config("antiVpnEnabled", "Whether the anti-VPN is enabled or " +
                "not.", true);
//        allowAbusers = new Administration.Config("allow-abusers", "Whether IPs marked as \"abuser\" are not kicked.",
//                false);
    }
}
