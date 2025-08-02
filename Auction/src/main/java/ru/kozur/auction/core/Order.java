package ru.kozur.auction.core;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor @Setter
@Getter
public class Order {
    public String playerName;
    public ItemStack itemStack;
    public String uuid;
    public int itemPrice;
    public long timestamp;
}
