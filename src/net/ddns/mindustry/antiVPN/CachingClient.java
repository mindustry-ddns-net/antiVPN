package net.ddns.mindustry.antiVPN;

import arc.util.Log;
import io.iplocate.client.IPLocateClient;
import io.iplocate.client.exceptions.IPLocateException;
import io.iplocate.client.model.IPLocateResponse;
import net.ddns.mindustry.antiVPN.config.PrivacyConfig;

import java.util.HashMap;

import static net.ddns.mindustry.antiVPN.config.TomlConfig.privacyConfig;

public class CachingClient {
    private IPLocateClient client;
    private final HashMap<String, IPLocateResponse> cache;

    CachingClient(String token) {
        client = new IPLocateClient(token);
        cache = new HashMap<>();
    }

    public void changeToken(String newToken) {
        client = new IPLocateClient(newToken);
    }

    public IPLocateResponse lookup(String ip) {
        IPLocateResponse response = this.cache.get(ip);
        Log.debug("Cache verify...");

        if (privacyConfig == null) {
            Log.warn("Unable to check IP! No toml configuration exists for the antiVPN.");
            return null;
        }

        try {
            if (!this.cache.containsKey(ip)) {
                Log.debug("Cache miss");
                response = this.client.lookup(ip);

                this.cache.put(ip, response);
            }
        } catch (IPLocateException e) {
            Log.warn("An exception occurred: @", e.getMessage());
            Log.warn("Assuming valid IP.");
            return null;
        }

        return response;
    }

    public boolean verify(String ip) {
        IPLocateResponse response = lookup(ip);
        return checkResponse(response);
    }

    public boolean checkResponse(IPLocateResponse response) {
        PrivacyConfig privacyMask = PrivacyConfig.from(response);
        return privacyMask.compareMask(privacyConfig) > Integer.MIN_VALUE;
    }

    public void clearCache() {
        Log.warn("Clearing antiVPN cache!");
        this.cache.clear();
    }
}
