package ru.kozur.auction.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public class ItemUtils {
    public static String itemStackToString(ItemStack inputStack) {
        return byteArrayToString(inputStack.serializeAsBytes());
    }

    public static ItemStack stringToItemStack(String bytesAsString) {
        return ItemStack.deserializeBytes(stringToByteArray(bytesAsString));
    }

    public static String byteArrayToString(byte[] array) {
        String finalString = "";

        for (int i = 0; i < array.length; i++) {
            byte b = array[i];

            finalString += (i == 0 ? "" : "%") + b;
        }

        return finalString;
    }

    public static byte[] stringToByteArray(String str) {
        String[] splitten = str.split("%");

        byte[] array = new byte[splitten.length];
        for (int i = 0; i < splitten.length; i++) {
            array[i] = Byte.parseByte(splitten[i]);
        }

        return array;
    }

    public static boolean hasKey(ItemStack item, String key) {
        return item.getItemMeta().getPersistentDataContainer().has(NamespacedKey.minecraft(key), PersistentDataType.STRING);
    }

    public static String getUUID(ItemStack item) {
        return item.getItemMeta().getPersistentDataContainer().get(NamespacedKey.minecraft("uuid"), PersistentDataType.STRING);
    }
}
