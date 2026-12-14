
package persistence;

import exception.InvalidOrderDataException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class OrderDatabaseStorage {

    private static final String URL =
            "jdbc:sqlserver://localhost;databaseName=TailorProDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "Tailor1234";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public List<Order> loadOrders() throws SQLException, InvalidOrderDataException {
        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT o.order_id, o.is_urgent, o.status,
                   c.customer_id, c.name AS customer_name, c.phone_num AS customer_phone,
                   m.chest, m.waist, m.hip, m.sleeve, m.length,
                   t.tailor_id, t.name AS tailor_name, t.phone_num AS tailor_phone,
                   t.speciality, t.active_orders_count
            FROM Orders o
            JOIN Customers c ON o.customer_id = c.customer_id
            JOIN Measurements m ON o.measurement_id = m.measurement_id
            LEFT JOIN Tailors t ON o.tailor_id = t.tailor_id
            ORDER BY o.order_id
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Measurements measurements = new Measurements(
                        rs.getDouble("chest"),
                        rs.getDouble("waist"),
                        rs.getDouble("hip"),
                        rs.getDouble("sleeve"),
                        rs.getDouble("length")
                );

                Customer customer = new Customer(
                        measurements,
                        rs.getString("customer_name"),
                        rs.getString("customer_phone"),
                        rs.getInt("customer_id")
                );

                Order order = new Order(
                        rs.getString("order_id"),
                        customer,
                        measurements,
                        rs.getBoolean("is_urgent")
                );

                int tailorId = rs.getInt("tailor_id");
                if (!rs.wasNull()) {
                    Tailor tailor = new Tailor(
                            rs.getString("tailor_name"),
                            rs.getString("tailor_phone"),
                            tailorId,
                            rs.getString("speciality"),
                            rs.getInt("active_orders_count")
                    );
                    order.assignTailor(tailor);
                }

                loadItemsForOrder(conn, order);
                order.updateStatus(rs.getString("status"));
                orders.add(order);
            }
        }

        return orders;
    }

    private void loadItemsForOrder(Connection conn, Order order) throws SQLException, InvalidOrderDataException {
        String itemSql = """
            SELECT item_id, item_type, base_price, fabric_from_shop,
                   special_design, lined, three_piece, alteration_type
            FROM OrderItems
            WHERE order_id = ?
            ORDER BY item_id
            """;

        try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
            ps.setString(1, order.getOrderId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String itemId = rs.getString("item_id");
                    String type = rs.getString("item_type");
                    double basePrice = rs.getDouble("base_price");
                    boolean fabricFromShop = rs.getBoolean("fabric_from_shop");

                    GarmentItem item = switch (type) {
                        case "DRESS" -> new DressItem(
                                rs.getBoolean("special_design"),
                                itemId,
                                basePrice,
                                fabricFromShop
                        );
                        case "EVENING_DRESS" -> new EveningDress(
                                rs.getBoolean("lined"),
                                rs.getBoolean("special_design"),
                                itemId,
                                basePrice,
                                fabricFromShop
                        );
                        case "SUIT" -> new SuitItem(
                                rs.getBoolean("three_piece"),
                                itemId,
                                basePrice,
                                fabricFromShop
                        );
                        case "ALTERATION" -> new AlterationItem(
                                rs.getString("alteration_type"),
                                itemId,
                                basePrice,
                                fabricFromShop
                        );
                        default -> throw new InvalidOrderDataException("Unknown item_type in DB: " + type);
                    };

                    order.addItem(item);
                }
            }
        }
    }

    public void saveOrders(List<Order> orders) throws SQLException {
        if (orders == null) {
            return;
        }

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Order order : orders) {
                    int customerId = order.getCustomer().getId();
                    upsertCustomer(conn, order.getCustomer());
                    int measurementId = upsertMeasurement(conn, customerId, order.getMeasurements());

                    Integer tailorId = (order.getAssignedTailor() != null)
                            ? order.getAssignedTailor().getId()
                            : null;
                    if (tailorId != null) {
                        upsertTailor(conn, order.getAssignedTailor());
                    }

                    upsertOrder(conn, order, measurementId, tailorId);
                    replaceOrderItems(conn, order);
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void upsertCustomer(Connection conn, Customer customer) throws SQLException {
        String updateSql = """
            UPDATE Customers
            SET name = ?, phone_num = ?
            WHERE customer_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhoneNum());
            ps.setInt(3, customer.getId());
            if (ps.executeUpdate() > 0) {
                return;
            }
        }

        String insertSql = """
            INSERT INTO Customers (customer_id, name, phone_num)
            VALUES (?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setInt(1, customer.getId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getPhoneNum());
            ps.executeUpdate();
        }
    }

    private int upsertMeasurement(Connection conn, int customerId, Measurements m) throws SQLException {
        String selectSql = """
            SELECT TOP 1 measurement_id
            FROM Measurements
            WHERE customer_id = ? AND chest = ? AND waist = ? AND hip = ? AND sleeve = ? AND length = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, customerId);
            ps.setDouble(2, m.getChest());
            ps.setDouble(3, m.getWaist());
            ps.setDouble(4, m.getHip());
            ps.setDouble(5, m.getSleeve());
            ps.setDouble(6, m.getLength());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("measurement_id");
                }
            }
        }

        String insertSql = """
            INSERT INTO Measurements (customer_id, chest, waist, hip, sleeve, length)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setDouble(2, m.getChest());
            ps.setDouble(3, m.getWaist());
            ps.setDouble(4, m.getHip());
            ps.setDouble(5, m.getSleeve());
            ps.setDouble(6, m.getLength());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve measurement_id after insert.");
    }

    private void upsertTailor(Connection conn, Tailor tailor) throws SQLException {
        String updateSql = """
            UPDATE Tailors
            SET name = ?, phone_num = ?, speciality = ?, active_orders_count = ?
            WHERE tailor_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, tailor.getName());
            ps.setString(2, tailor.getPhoneNum());
            ps.setString(3, tailor.getSpeciality());
            ps.setInt(4, tailor.getActiveOrdersCount());
            ps.setInt(5, tailor.getId());
            if (ps.executeUpdate() > 0) {
                return;
            }
        }

        String insertSql = """
            INSERT INTO Tailors (tailor_id, name, phone_num, speciality, active_orders_count)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setInt(1, tailor.getId());
            ps.setString(2, tailor.getName());
            ps.setString(3, tailor.getPhoneNum());
            ps.setString(4, tailor.getSpeciality());
            ps.setInt(5, tailor.getActiveOrdersCount());
            ps.executeUpdate();
        }
    }

    private void upsertOrder(Connection conn, Order order, int measurementId, Integer tailorId) throws SQLException {
        String updateSql = """
            UPDATE Orders
            SET customer_id = ?, tailor_id = ?, measurement_id = ?, is_urgent = ?, status = ?
            WHERE order_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setInt(1, order.getCustomer().getId());
            if (tailorId != null) {
                ps.setInt(2, tailorId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, measurementId);
            ps.setBoolean(4, order.isUrgent());
            ps.setString(5, order.getStatus());
            ps.setString(6, order.getOrderId());
            if (ps.executeUpdate() > 0) {
                return;
            }
        }

        String insertSql = """
            INSERT INTO Orders (order_id, customer_id, tailor_id, measurement_id, is_urgent, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, order.getOrderId());
            ps.setInt(2, order.getCustomer().getId());
            if (tailorId != null) {
                ps.setInt(3, tailorId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, measurementId);
            ps.setBoolean(5, order.isUrgent());
            ps.setString(6, order.getStatus());
            ps.executeUpdate();
        }
    }

    private void replaceOrderItems(Connection conn, Order order) throws SQLException {
        String deleteSql = "DELETE FROM OrderItems WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
            ps.setString(1, order.getOrderId());
            ps.executeUpdate();
        }

        String insertSql = """
            INSERT INTO OrderItems (
                item_id, order_id, item_type, base_price, fabric_from_shop,
                special_design, lined, three_piece, alteration_type
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (GarmentItem item : order.getItems()) {
                ps.setString(1, item.getItemId());
                ps.setString(2, order.getOrderId());
                ps.setDouble(4, item.getBasePrice());
                ps.setBoolean(5, item.isFabricFromShop());

                ps.setNull(6, Types.BIT);
                ps.setNull(7, Types.BIT);
                ps.setNull(8, Types.BIT);
                ps.setNull(9, Types.VARCHAR);

                if (item instanceof EveningDress evening) {
                    ps.setString(3, "EVENING_DRESS");
                    ps.setBoolean(6, evening.isSpecialDesign());
                    ps.setBoolean(7, evening.isLined());
                } else if (item instanceof DressItem dress) {
                    ps.setString(3, "DRESS");
                    ps.setBoolean(6, dress.isSpecialDesign());
                } else if (item instanceof SuitItem suit) {
                    ps.setString(3, "SUIT");
                    ps.setBoolean(8, suit.isThreePiece());
                } else if (item instanceof AlterationItem alt) {
                    ps.setString(3, "ALTERATION");
                    ps.setString(9, alt.getAlterationType());
                }

                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}