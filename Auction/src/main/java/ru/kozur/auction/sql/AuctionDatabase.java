package ru.kozur.auction.sql;


import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import ru.kozur.auction.Auction;
import ru.kozur.auction.core.Order;
import ru.kozur.auction.utils.ItemUtils;

import java.sql.*;
import java.util.ArrayList;

public class AuctionDatabase {

    private HikariDataSource src;

    public AuctionDatabase(String host, int port, String database, String user, String password) {
        Bukkit.getScheduler().runTaskAsynchronously(Auction.getInstance(), () -> {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?allowMultiQueries=true&allowPublicKeyRetrieval=true");

            hikariConfig.setUsername(user);
            hikariConfig.setPassword(password);

            hikariConfig.addDataSourceProperty("cachePrepStmts", true);
            hikariConfig.addDataSourceProperty("prepStmtCacheSize", 256);
            hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", 2048);
            hikariConfig.addDataSourceProperty("allowPublicKeyRetrieval", true);
            hikariConfig.addDataSourceProperty("useSSL", false);

            src = new HikariDataSource(hikariConfig);
            src.setMaximumPoolSize(999);

            this.createTables();
        });
    }

    @SneakyThrows
    public void createTables() {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS auctions (" +
                    "id INTEGER AUTO_INCREMENT PRIMARY KEY, " +
                    "playerName TEXT NOT NULL, " +
                    "itemStack TEXT NOT NULL, " +
                    "uuid TEXT NOT NULL, " +
                    "itemPrice INTEGER NOT NULL, " +
                    "timestamp BIGINT NOT NULL)");
        }
    }

    public void saveOrder(Order order) {
        String serializedItemstack = ItemUtils.itemStackToString(order.getItemStack());

        Bukkit.getScheduler().runTaskAsynchronously(Auction.getInstance(), () -> {
            String query = "INSERT INTO auctions (playerName, itemStack, uuid, itemPrice, timestamp) VALUES (?, ?, ?, ?, ?)";

            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, order.getPlayerName());
                ps.setString(2, serializedItemstack);
                ps.setString(3, order.getUuid());
                ps.setInt(4, order.getItemPrice());
                ps.setLong(5, order.getTimestamp());

                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    @SneakyThrows
    public ArrayList<Order> getOrders(int page) {
        int offset = page * 45;

        return this.executeQuery("SELECT * FROM auctions ORDER BY id DESC LIMIT 45 OFFSET " + offset + ";", rs -> {
            ArrayList<Order> orders = new ArrayList<>();

            while (rs.next()) {
                orders.add(new Order(
                        rs.getString("playerName"),
                        ItemUtils.stringToItemStack(rs.getString("itemStack")),
                        rs.getString("uuid"),
                        rs.getInt("itemPrice"),
                        rs.getLong("timestamp")
                ));
            }
            return orders;
        });
    }

    @SneakyThrows
    public int getItemsCount() {
        return this.executeQuery("SELECT COUNT(*) FROM auctions", rs -> {
            int amount = 0;

            if (rs.next()) {
                amount += rs.getInt(1);
            }
            return amount;
        });
    }

    @SneakyThrows
    public Order getOrder(String uuid) {
        String query = "SELECT * FROM auctions WHERE `uuid` = ?;";

        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(query)) {
            ps.setString(1, uuid);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Order(
                            rs.getString("playerName"),
                            ItemUtils.stringToItemStack(rs.getString("itemStack")),
                            rs.getString("uuid"),
                            rs.getInt("itemPrice"),
                            rs.getLong("timestamp")
                    );
                }
            }
        }

        return null;
    }

    @SneakyThrows
    public void deleteAuctionItem(String uuid) {
        String query = "DELETE FROM auctions WHERE `uuid` = ?;";

        try (Connection c = connect(); PreparedStatement st = c.prepareStatement(query)) {
            st.setString(1, uuid);
            st.executeUpdate();
        }
    }

    public int getMaxPage() {
        int page = (int) Math.ceil((double) this.getItemsCount() / 45);
        if (page == 0) return 1;

        return (int) Math.ceil((double) this.getItemsCount() / 45);
    }

    private Connection connect() throws SQLException {
        return src.getConnection();
    }

    @FunctionalInterface
    public interface ResultSetHandler<T> {
        T handle(ResultSet rs) throws SQLException;
    }

    public <T> T executeQuery(String query, ResultSetHandler<T> handler) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            return handler.handle(rs);
        }
    }
}
