package net.ddns.mindustry.antiVPN;

import arc.Core;
import arc.struct.ObjectSet;

public class IpWhitelist {
    ObjectSet whitelist;
    final String settingsName = "ip-whitelist";

    public IpWhitelist() {
        this.whitelist = Core.settings.getJson(settingsName, ObjectSet.class, ObjectSet::new);
    }

    public void addIp(String ip) {
        this.whitelist.add(ip);
        Core.settings.putJson(settingsName, this.whitelist);
    }

    public boolean containsIp(String ip) {
        return this.whitelist.contains(ip);
    }
}
