package net.ddns.mindustry.antiVPN;

import arc.util.CommandHandler;
import mindustry.mod.Plugin;

public class Main extends Plugin {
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
