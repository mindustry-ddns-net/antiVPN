package net.ddns.mindustry.antiVPN.config;

import io.iplocate.client.model.PrivacyDetails;

/**
 * Configuration specifying which privacy methods are not allowed.
 * Although "abuser" isn't privacy per se, it's still there for conciseness.
 * Bogon is excluded since it's not expected that an IP will be bogon. If you have players that are connecting with a
 * bogon IP, then you have larger issues to worry about.
 */
public class PrivacyConfig {
    Boolean abuser;
    Boolean hosting;
    Boolean icloudRelay;
    Boolean proxy;
    Boolean tor;
    Boolean vpn;

    public PrivacyConfig(Boolean abuser, Boolean hosting, Boolean icloudRelay, Boolean proxy, Boolean tor, Boolean vpn) {
        this.abuser = abuser;
        this.hosting = hosting;
        this.icloudRelay = icloudRelay;
        this.proxy = proxy;
        this.tor = tor;
        this.vpn = vpn;
    }

    public static PrivacyConfig from(PrivacyDetails privacyDetails) {
        return new PrivacyConfig(
                privacyDetails.isAbuser(),
                privacyDetails.isHosting(),
                privacyDetails.isIcloudRelay(),
                privacyDetails.isProxy(),
                privacyDetails.isTor(),
                privacyDetails.isVpn()
        );
    }

    public int toMask() {
        int mask = Integer.MIN_VALUE;
        int maskValue = 0;

        mask += (this.abuser? 1 : 0)        << maskValue++;
        mask += (this.hosting? 1 : 0)       << maskValue++;
        mask += (this.icloudRelay? 1 : 0)   << maskValue++;
        mask += (this.proxy? 1 : 0)         << maskValue++;
        mask += (this.tor? 1 : 0)           << maskValue++;
        mask += (this.vpn? 1 : 0)           << maskValue;

        return mask;
    }

    /**
     * Compares the current mask against another mask. Useful for comparing a config against a returned mask.
     * @param configMask The mask to compare against.
     * @return 0b0 if the current mask fits the other mask; otherwise, a value larger than 0b0.
     */
    public int compare(PrivacyConfig configMask) {
        return this.toMask() & configMask.toMask();
    }
}
