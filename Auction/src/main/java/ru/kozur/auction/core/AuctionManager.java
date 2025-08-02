package ru.kozur.auction.core;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.auction.Auction;
import ru.kozur.auction.utils.ItemUtils;
import ru.kozur.auction.utils.Utils;

import java.util.ArrayList;
import java.util.HashMap;

import static org.bukkit.Bukkit.getScheduler;

public class AuctionManager {
    public HashMap<String, Integer> pages;
    public static String auctionMainTitle = "&#084CFBА&#0953F7у&#0B5AF4к&#0C61F0ц&#0D68EDи&#0F6EE9о&#1075E6н";

    public AuctionManager() {
        pages = new HashMap<>();
    }

    public boolean processingError(int price, Player player, ItemStack item) {
        if (price < 10) {
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fМинимальная цена на этот товар&c $10!"));
            return true;
        }

        if (price > 10000000) {
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fМаксимальная цена на этот товар&c $10000000   !"));
            return true;
        }

        if (item.getType() == Material.AIR) {
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fВы не можете выставить воздух!"));
            return true;
        }

        return false;
    }

    public boolean processingError(ItemStack item, Inventory clickedInventory, Inventory topInventory) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return true;
        }

        return !clickedInventory.equals(topInventory);
    }

    private boolean processingError(ItemStack item, Player player, Order order) {
        if (item == null) {
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &cЭтот предмет уже купили"));
            this.generatePage(player);
            return true;
        }

        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fИнвентарь полон, освободите место!"));
            return true;
        }

        if (player.getName().equals(order.getPlayerName())) {

            Auction.getInstance().getDatabase().deleteAuctionItem(order.getUuid());
            player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fВы убрали предмет с продажи!"));

            player.getInventory().addItem(order.getItemStack());

            this.generatePage(player);

            return true;
        }

        return false;
    }

    public void setPage(Player player, int page) {
        pages.put(player.getName(), page);
    }

    public int getPage(Player player) {
        if (pages.get(player.getName()) == null) this.setPage(player, 0);

        return pages.get(player.getName());
    }

    public void generatePage(Player player) {
        int page = getPage(player);
        int maxPage = Auction.getInstance().getDatabase().getMaxPage();

        this.setPage(player, page);
        Inventory inventory = Bukkit.createInventory(null, 54, StringAPI.asColor(String.format("%s &#148ADB(%s/%s)", auctionMainTitle, page + 1, maxPage)));

        this.setupAuctionMenu(inventory, page, maxPage);

        ArrayList<Order> orders = Auction.getInstance().getDatabase().getOrders(page);

        for (int i = 0; i < orders.size(); i++) {
            inventory.setItem(i, this.addItemDescription(player, orders.get(i)));
        }

        getScheduler().runTask(Auction.getInstance(), () -> {
            player.openInventory(inventory);
        });
    }

    private ItemStack addItemDescription(Player player, Order order) {
        StringBuilder text = new StringBuilder();

        if (player.getName().equals(order.getPlayerName()))
            text.append(StringAPI.asColor("&#fbf408➡ Нажмите, &fчтобы &#084CFBзабрать"));
        else
            text.append(StringAPI.asColor("&#fbf408➡ Нажмите, &fчтобы &aкупить"));

        long now = 86400 - (System.currentTimeMillis() - order.getTimestamp()) / 1000;

        return new ItemBuilder(order.getItemStack())
                .lore(
                        StringAPI.asColor("&#0BFB08⛀ " + "&fЦена &a$" + Utils.formatPrice(order.getItemPrice())),
                        StringAPI.asColor("&#fbf408⭐ " + "&fПродавец: &#fbf408" + order.getPlayerName()),
                        StringAPI.asColor("&#fbf408⌛ " + "&fИстекает через: &#fbf408" + Utils.formatTime((int) now)),
                        String.valueOf(text)
                )
                .persistentData("uuid", order.getUuid())
                .build();
    }

    public void tryBuyItem(Player player, ItemStack item) {
        String uuid = ItemUtils.getUUID(item);

        Order auctionOrder = Auction.getInstance().getDatabase().getOrder(uuid);

        boolean isCause = this.processingError(item, player, auctionOrder);
        if (isCause) return;

        Auction.getInstance().getDatabase().deleteAuctionItem(uuid);
        player.getInventory().addItem(item);

        this.generatePage(player);

        player.sendMessage(StringAPI.asColor(String.format("&#08FBDD❖ Вы купили предмет %s",item.getType())));
    }

    private void setupAuctionMenu(Inventory inventory, int page, int maxPage) {
        ItemStack netherStar = new ItemBuilder(Material.NETHER_STAR)
                .name(StringAPI.asColor("&6[☀] &eОбновить страницу"))
                .lore(StringAPI.asColor("&fПри клике позволяет"), StringAPI.asColor("&fобновить список предметов"))
                .persistentData("update", true)
                .build();

        ItemStack arrowLeft = new ItemBuilder(Material.SPECTRAL_ARROW)
                .name(StringAPI.asColor("&6[≪] &eЛистнуть влево"))
                .lore(StringAPI.asColor("&fПри клике позволяет"), StringAPI.asColor("&fперейти к предыдущей странице"))
                .persistentData("back", true)
                .build();
        ItemStack arrowRight = new ItemBuilder(Material.SPECTRAL_ARROW)
                .name(StringAPI.asColor("&6[≫] &eЛистнуть вправо"))
                .lore(StringAPI.asColor("&fПри клике позволяет"), StringAPI.asColor("&fперейти к следующей странице"))
                .persistentData("next", true)
                .build();
        ItemStack hopper = new ItemBuilder(Material.HOPPER)
                .name(StringAPI.asColor("&6[❖] &eХранилище"))
                .lore(StringAPI.asColor("&fЗдесь хранятся предметы,"), StringAPI.asColor("&fкоторые Вы продаете, или"), StringAPI.asColor("&fваши купленные предметы"))
                .persistentData("storage", true)
                .build();

        ItemStack category = new ItemBuilder(Material.CHEST)
                .name(StringAPI.asColor("&6[❖] &eКатегории"))
                .lore(StringAPI.asColor("&fВ этом меню можно"), StringAPI.asColor("&fудобно отсортировать"), StringAPI.asColor("&fтовары по категориям"))
                .persistentData("category", true)
                .build();


        if (page > 0) inventory.setItem(48, arrowLeft);
        if (page + 1 < maxPage) inventory.setItem(50, arrowRight);

        inventory.setItem(52, category);
        inventory.setItem(49, netherStar);
        inventory.setItem(46, hopper);
    }

}
