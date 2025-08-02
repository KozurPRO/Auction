package ru.kozur.auction.core;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.auction.Auction;
import ru.kozur.auction.utils.ItemUtils;

public class EventProcessor implements Listener {
    @EventHandler
    private void on(InventoryClickEvent evt) {
        Player player = (Player) evt.getView().getPlayer();
        ItemStack clickedItem = evt.getCurrentItem();
        AuctionManager auctionManager = Auction.getInstance().getAuctionManager();


        boolean isCause = auctionManager.processingError(clickedItem, evt.getClickedInventory(), evt.getView().getTopInventory());

        if (isCause) return;

        if (evt.getView().getTitle().contains(StringAPI.asColor(AuctionManager.auctionMainTitle))) {
            evt.setCancelled(true);

            int page = auctionManager.getPage(player);

            if (evt.getSlot() < 45) {
                Bukkit.getScheduler().runTaskAsynchronously(Auction.getInstance(), () -> {
                    Auction.getInstance().getAuctionManager().tryBuyItem(player, clickedItem);
                });
            }

            if (ItemUtils.hasKey(clickedItem, "back")) {
                if (page > 0) {
                    auctionManager.setPage(player, page - 1);
                    auctionManager.generatePage(player);
                }
            }

            if (ItemUtils.hasKey(clickedItem, "next")) {
                int maxPage = Auction.getInstance().getDatabase().getMaxPage();

                if (page + 1 < maxPage) {
                    auctionManager.setPage(player, page + 1);
                    auctionManager.generatePage(player);
                }
            }

            if (ItemUtils.hasKey(clickedItem, "update")) {
                auctionManager.generatePage(player);
            }
        }
    }
}
