package ru.kozur.auction.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.auction.Auction;
import ru.kozur.auction.core.ItemBuilder;
import ru.kozur.auction.core.Order;
import ru.kozur.auction.utils.Utils;

import java.util.UUID;

public class AuctionCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player player) {
            if (args.length > 1 && args[0].equalsIgnoreCase("sell")) {
                ItemStack item = player.getInventory().getItemInMainHand();
                int price = Utils.tryParseInt(args[1]);

                boolean isCause = Auction.getInstance().getAuctionManager().processingError(price, player, item);
                if (isCause) return false;

                String uuid = UUID.randomUUID().toString();

                ItemStack i = new ItemBuilder(item)
                        .persistentData("uuid", uuid)
                        .build();

                Auction.getInstance().getDatabase().saveOrder(new Order(player.getName(), i, uuid, price, System.currentTimeMillis()));

                player.sendMessage(StringAPI.asColor("&#08FBDD❖ &fПредмет &c" + i.getType() + "&f выставлен на продажу!"));
                item.setAmount(0);
                return true;
            }

            if (args.length < 1) {
                Bukkit.getScheduler().runTaskAsynchronously(Auction.getInstance(), () -> {
                    Auction.getInstance().getAuctionManager().generatePage(player);
                });
            }
        }
        return true;
    }
}
