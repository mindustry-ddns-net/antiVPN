package net.ddns.mindustry.antiVPN;

import arc.util.Log;
import mindustry.game.EventType;

import java.util.Random;

import static net.ddns.mindustry.antiVPN.Configs.*;
import static net.ddns.mindustry.antiVPN.Main.ipWhitelist;

public class Events {
    private static String previousToken = "";
    protected static CachingClient client;
    private static final Random hexGenerator = new Random();

    public static void load() {
        arc.Events.on(EventType.PlayerConnect.class, Events::PlayerJoin);
    }

    static void PlayerJoin(EventType.PlayerConnect event) {
        if (event.player.admin() || ipWhitelist.containsIp(event.player.ip())) {
            Log.info(ipWhitelist.containsIp(event.player.ip()));
            return;
        }

        if (apiToken.string().isEmpty()) {
            Log.warn("There is no token for the IPLocate.io API.");
            return;
        } else if (!enabled.bool()) {
            return;
        } else if (!previousToken.equals(apiToken.string())) {
            Log.debug("Token change detected. Updating IPLocate.io API token.");
            client = new CachingClient(apiToken.string());
            previousToken = apiToken.string();
        }

        boolean notAllowed = client.verify(event.player.ip());

        if (notAllowed) {
            String id = Integer.toHexString(hexGenerator.nextInt());
            Log.info("Kicking @ / @ / @ for potentially anonymizing IP. Kick ID: @", event.player.ip(),
                    event.player.uuid(), event.player.plainName(), id);
            event.player.kick(String.format("IP anonymization/abuse is not allowed. If you believe that this is a " +
                    "mistake, then contact us via Discord ([sky]https://discord.gg/6gaRWsp[]) and provide the kick ID " +
                    "([accent]%s[]).", id), 60 * 1000);
        }
    }
}
