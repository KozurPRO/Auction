package ru.kozur.auction;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import ru.kozur.auction.commands.AuctionCommand;
import ru.kozur.auction.core.AuctionManager;
import ru.kozur.auction.core.EventProcessor;
import ru.kozur.auction.sql.AuctionDatabase;

public final class Auction extends JavaPlugin {
    @Getter
    public static Auction instance;
    @Getter
    public AuctionDatabase database;
    @Getter
    public AuctionManager auctionManager;

    @Override
    public void onEnable() {
        instance = this;
        database = new AuctionDatabase("127.0.0.1", 3306, "serverdb", "root", "newrootpassword");
        auctionManager = new AuctionManager();

        getServer().getPluginCommand("ah").setExecutor(new AuctionCommand());
        getServer().getPluginManager().registerEvents(new EventProcessor(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
