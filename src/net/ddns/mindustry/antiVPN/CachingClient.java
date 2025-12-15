package net.ddns.mindustry.antiVPN;

import arc.util.Log;
import io.iplocate.client.IPLocateClient;
import io.iplocate.client.exceptions.IPLocateException;
import io.iplocate.client.model.IPLocateResponse;
import io.iplocate.client.model.PrivacyDetails;

import java.util.HashMap;

public class CachingClient {
    private IPLocateClient client;
    private final HashMap<String, IPLocateResponse> cache;

    CachingClient(String token) {
        client = new IPLocateClient(token);
        cache = new HashMap<>();
    }

    public void change_token(String newToken) {
        client = new IPLocateClient(newToken);
    }

    public boolean lookup(String ip) {
        IPLocateResponse response = this.cache.get(ip);
        Log.debug("Cache lookup...");

        try {
            if (!this.cache.containsKey(ip)) {
                Log.debug("Cache miss");
                response = this.client.lookup(ip);

                this.cache.put(ip, response);
            }
        } catch (IPLocateException e) {
            Log.warn("An exception occurred: @", e.getMessage());
            Log.warn("Assuming valid IP.");
            return false;
        }


        return checkResponse(response);
    }

    public boolean checkResponse(IPLocateResponse response) {
        PrivacyDetails privacy = response.getPrivacy();
        // why couldn't they provide a better api for this
        return privacy.isAbuser() || privacy.isProxy() || privacy.isHosting() || privacy.isVpn() || privacy.isAnonymous()
                || privacy.isIcloudRelay() || privacy.isTor();
    }
}
