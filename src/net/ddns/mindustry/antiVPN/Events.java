package net.ddns.mindustry.antiVPN;

import arc.util.Log;
import io.iplocate.client.IPLocateClient;
import io.iplocate.client.model.IPLocateResponse;
import io.iplocate.client.model.PrivacyDetails;
import mindustry.game.EventType;

import static net.ddns.mindustry.antiVPN.Configs.apiToken;
import static net.ddns.mindustry.antiVPN.Configs.enabled;

public class Events {
    private static String previousToken = "";
    private static IPLocateClient client;

    public static void load() {
        arc.Events.on(EventType.PlayerConnect.class, Events::PlayerJoin);
    }

    static void PlayerJoin(EventType.PlayerConnect event) {
        if (event.player.admin()) {
            return;
        }

        if (apiToken.string().isEmpty()) {
            Log.warn("There is no token for the IPLocate.io API.");
            return;
        } else if (!enabled.bool()) {
            return;
        } else if (!previousToken.equals(apiToken.string())) {
            Log.debug("Token change detected. Updating IPLocate.io API token.");
            client = new IPLocateClient(apiToken.string());
            previousToken = apiToken.string();
        }

        IPLocateResponse lookupResult = client.lookup(event.player.ip());
        PrivacyDetails privacyDetails = lookupResult.getPrivacy();

        if (privacyDetails.isVpn() || privacyDetails.isProxy()) {
            Log.info("Kicking @ / @ for potentially using a VPN.", event.player.ip(), event.player.uuid());
            event.player.kick("VPNs and proxies are not allowed. If you believe that this is a mistake, then " +
                    "contact us via Discord: [sky]https://discord.gg/6gaRWsp[]", 0);
        }
    }
}
