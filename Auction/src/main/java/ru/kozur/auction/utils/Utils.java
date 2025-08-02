package ru.kozur.auction.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Utils {
    public static int tryParseInt(final String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String formatTime(int time) {
        int days = time / 86400;
        int hours = (time % 86400) / 3600;
        int minutes = ((time % 86400) % 3600) / 60;
        int seconds = ((time % 86400) % 3600) % 60;

        StringBuilder formattedTime = new StringBuilder();
        if (days > 0) {
            formattedTime.append(days).append(" дн. ");
        }
        if (hours > 0) {
            formattedTime.append(hours).append(" ч. ");
        }
        if (minutes > 0) {
            formattedTime.append(minutes).append(" мин. ");
        }
        if (seconds > 0) {
            formattedTime.append(seconds).append(" сек.");
        }

        return formattedTime.toString();
    }

    public static String formatPrice(int price) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        DecimalFormat decimalFormat = new DecimalFormat("#,###", symbols);
        return decimalFormat.format(price);
    }
}
