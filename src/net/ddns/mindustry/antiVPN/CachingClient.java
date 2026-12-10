package net.ddns.mindustry.antiVPN;

import arc.util.Log;
import io.iplocate.client.IPLocateClient;
import io.iplocate.client.exceptions.IPLocateException;
import io.iplocate.client.model.IPLocateResponse;
import net.ddns.mindustry.antiVPN.config.PrivacyConfig;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.HashMap;

import static net.ddns.mindustry.antiVPN.Configs.cacheLifetime;
import static net.ddns.mindustry.antiVPN.config.TomlConfig.privacyConfig;

public class CachingClient {
    private IPLocateClient client;
    private final HashMap<String, CacheObject> cache;

    public static record CacheObject(
            Timestamp timestamp,
            IPLocateResponse response
    ) {}

    CachingClient(String token) {
        client = new IPLocateClient(token);
        cache = new HashMap<>();
    }

    public void changeToken(String newToken) {
        client = new IPLocateClient(newToken);
    }

    public IPLocateResponse lookup(String ip) {
        Log.debug("Cache verify...");

        if (privacyConfig == null) {
            Log.warn("Unable to check IP! No toml configuration exists for the antiVPN.");
            return null;
        }

        try {
            if (!this.cache.containsKey(ip)) {
                Log.debug("Cache miss");
                IPLocateResponse response = this.client.lookup(ip);

                this.cache.put(ip, new CacheObject(Timestamp.from(Instant.now()), response));
            }
        } catch (IPLocateException e) {
            Log.warn("An exception occurred: @", e.getMessage());
            Log.warn("Assuming valid IP.");
            return null;
        }

        CacheObject object = this.cache.get(ip);
        IPLocateResponse response = object.response;

        Duration lifetime;

        try {
            lifetime = Duration.parse(cacheLifetime.string());
        } catch (DateTimeParseException e) {
            Log.err("Cannot parse cache-lifetime config. Please ensure that it is valid!");
            Log.err(e);
            lifetime = Duration.ZERO.plusDays(365);
        }

        if (object.timestamp.before(Timestamp.from(Instant.now().minus(lifetime)))) {
            this.cache.remove(ip);
            response = lookup(ip); // recursion jumpscare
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
