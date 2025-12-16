package net.ddns.mindustry.antiVPN;

import arc.util.CommandHandler;
import mindustry.mod.Plugin;

public class Main extends Plugin {
    static {
//        System.setProperty("java.net.useSystemProxies", "true");
        // this is hardcoded, which sucks, but not much I can do about it given the nature of things
        System.setProperty("https.proxyHost", "10.1.0.253");
        System.setProperty("https.proxyPort", "3128");
    }

    public static IpWhitelist ipWhitelist = new IpWhitelist();

    @Override
    public void init() {
        Configs.load();
        Events.load();
    }

    @Override
    public void registerServerCommands(CommandHandler handler) {
        ServerCommands.load(handler);
    }
}
