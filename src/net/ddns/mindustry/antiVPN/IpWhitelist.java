package net.ddns.mindustry.antiVPN;

import arc.Core;
import arc.struct.ObjectSet;

public class IpWhitelist {
    ObjectSet<String> whitelist;
    final String settingsName = "ip-whitelist";

    public IpWhitelist() {
        this.whitelist = Core.settings.getJson(settingsName, ObjectSet.class, ObjectSet::new);
    }

    public void addSubnet(String subnet) {
        this.whitelist.add(subnet);
        Core.settings.putJson(settingsName, this.whitelist);
    }

    public void removeSubnet(String subnet) {
        for (String candidate : this.whitelist) {
            if (!candidate.startsWith(subnet)) {
                continue;
            }

            this.whitelist.remove(candidate);
        }

        Core.settings.putJson(settingsName, this.whitelist);
    }

    public ObjectSet<String> getSubnets() {
        return new ObjectSet<>(this.whitelist);
    }

    public boolean containsIp(String ip) {
        for (String subnet : this.whitelist) {
            if (ip.startsWith(subnet)) {
                return true;
            }
        }

        return false;
    }
}
