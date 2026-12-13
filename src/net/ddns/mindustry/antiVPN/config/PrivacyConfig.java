package net.ddns.mindustry.antiVPN.config;

import io.iplocate.client.model.IPLocateResponse;
import io.iplocate.client.model.PrivacyDetails;

/**
 * Configuration specifying which privacy methods are not allowed.
 * Although "abuser" isn't privacy per se, it's still there for conciseness.
 * Bogon is excluded since it's not expected that an IP will be bogon. If you have players that are connecting with a
 * bogon IP, then you have larger issues to worry about.
 * `hostingAsn` and `hosting` are the same in the sense that they represent the same idea; however, an IP block may be
 * listed as "hosting" without actually being hosting, and vice versa. Hence, the need for the distinction.
 */
public class PrivacyConfig {
    public Boolean abuser;
    public Boolean hosting;
    public Boolean icloudRelay;
    public Boolean proxy;
    public Boolean tor;
    public Boolean vpn;
    public Boolean hostingAsn;

    public PrivacyConfig(Boolean abuser, Boolean hosting, Boolean icloudRelay, Boolean proxy, Boolean tor, Boolean vpn,
                         Boolean hostingAsn) {
        this.abuser = abuser;
        this.hosting = hosting;
        this.icloudRelay = icloudRelay;
        this.proxy = proxy;
        this.tor = tor;
        this.vpn = vpn;
        this.hostingAsn = hostingAsn;
    }

    public static PrivacyConfig from(IPLocateResponse ipDetails) {
        PrivacyDetails privacyDetails = ipDetails.getPrivacy();
        return new PrivacyConfig(
                privacyDetails.isAbuser(),
                privacyDetails.isHosting(),
                privacyDetails.isIcloudRelay(),
                privacyDetails.isProxy(),
                privacyDetails.isTor(),
                privacyDetails.isVpn(),
                ipDetails.getAsn().getType().equals("hosting")
        );
    }

    public static PrivacyConfig from(int flags) {
        int maskValue = 0;

        boolean abuser = ((flags >> maskValue++) % 2) == -1;
        boolean hosting = ((flags >> maskValue++) % 2) == -1;
        boolean icloudRelay = ((flags >> maskValue++) % 2) == -1;
        boolean proxy = ((flags >> maskValue++) % 2) == -1;
        boolean tor = ((flags >> maskValue++) % 2) == -1;
        boolean vpn = ((flags >> maskValue++) % 2) == -1;
        boolean hostingAsn = ((flags >> maskValue) % 2) == -1;

        return new PrivacyConfig(abuser, hosting, icloudRelay, proxy, tor, vpn, hostingAsn);
    }

    public int toMask() {
        int mask = Integer.MIN_VALUE;
        int maskValue = 0;

        mask += (this.abuser? 1 : 0)        << maskValue++;
        mask += (this.hosting? 1 : 0)       << maskValue++;
        mask += (this.icloudRelay? 1 : 0)   << maskValue++;
        mask += (this.proxy? 1 : 0)         << maskValue++;
        mask += (this.tor? 1 : 0)           << maskValue++;
        mask += (this.vpn? 1 : 0)           << maskValue++;
        mask += (this.hostingAsn? 1 : 0)    << maskValue;

        return mask;
    }

    /**
     * Compares the current mask against another mask. Useful for comparing a config against a returned mask.
     * @param configMask The mask to compare against.
     * @return 0b0 if the current mask fits the other mask; otherwise, a value larger than 0b0.
     */
    public int compareMask(PrivacyConfig configMask) {
        return this.toMask() & configMask.toMask();
    }

    /**
     * Compares the current mask against another mask. Useful for comparing a config against a returned mask.
     * @param configMask The mask to compare against.
     * @return A `PrivacyConfig` object representing the values that are overlapping.
     */
    public PrivacyConfig compare(PrivacyConfig configMask) { return PrivacyConfig.from(this.compareMask(configMask)); }
}
