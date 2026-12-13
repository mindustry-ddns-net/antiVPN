package net.ddns.mindustry.antiVPN.config;

import arc.util.Log;
import com.moandjiezana.toml.Toml;
import mindustry.net.Administration;

import java.io.File;

public class TomlConfig {
    static Administration.Config tomlLocation = new Administration.Config("antivpn-config-file", "The location of the config file for the antiVPN",
            "", TomlConfig::load);
    public static PrivacyConfig privacyConfig = null;

    public static void load() {
        if (tomlLocation.string().isEmpty()) {
            Log.warn("The location for the antiVPN configuration file is not set. Please configure the file " +
                    "location via \"config antivpn-config-file [absolute path]\".");
            return;
        }

        File tomlFile = new File(tomlLocation.string());

        if (!tomlFile.exists()) {
            Log.err("The configured location for the antiVPN configuration file is invalid. Please ensure that " +
                    "the parent directories exist.");
            return;
        }

        Toml toml = new Toml().read(tomlFile);
        privacyConfig = toml.to(PrivacyConfig.class);
    }
}
