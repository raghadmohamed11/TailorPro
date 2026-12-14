

/**
 *
 * @author nado7
 */

import exception.InvalidOrderDataException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import manager.OrderManager;
import model.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import persistence.OrderDatabaseStorage;
import strategy.*;

public class OrderSystemTest {

    private static final String DB_URL =
            "jdbc:sqlserver://localhost;databaseName=TailorProDB;encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "Tailor1234";

    private void deleteTestOrderFromDb(String orderId) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement psItems = conn.prepareStatement("DELETE FROM OrderItems WHERE order_id = ?")) {
                psItems.setString(1, orderId);
                psItems.executeUpdate();
            }
            try (PreparedStatement psOrder = conn.prepareStatement("DELETE FROM Orders WHERE order_id = ?")) {
                psOrder.setString(1, orderId);
                psOrder.executeUpdate();
            }
        }
    }

    @Test
    public void testGarmentItemCalculatePrice() {
        GarmentItem suit = new SuitItem(true, "11", 500.0, true);                        // 500 + 400 + 200 = 1100.0
        GarmentItem alteration = new AlterationItem("shortening", "12", 50.0, false);   // 50.0
        GarmentItem dress = new DressItem(true, "13", 400.0, false);                     // 400 + 300 = 700.0
        GarmentItem evening = new EveningDress(true, false, "14", 800.0, true);        // 800 + 200 + 100 = 1100.0

        assertEquals(1100.0, suit.calculatePrice(), 0.001);
        assertEquals(50.0, alteration.calculatePrice(), 0.001);
        assertEquals(700.0, dress.calculatePrice(), 0.001);
        assertEquals(1100.0, evening.calculatePrice(), 0.001);
    }

    @Test
    public void testPricingStrategies() {
        PricingStrategy standard = new StandardPricing();
        PricingStrategy urgent = new UrgentPricing();

        assertEquals(1000.0, standard.applyPricing(1000.0), 0.001);
        assertEquals(1250.0, urgent.applyPricing(1000.0), 0.001);
    }

    @Test
    public void testOrderMangerAddDuplicateAndRevenue() throws InvalidOrderDataException {
        OrderManager manager = new OrderManager();
        Measurements m = new Measurements(90, 72, 96, 60, 140);
        Customer c = new Customer(m, "Nada", "0120", 21);

        Order o1 = new Order("ORD1", c, m, false);
        o1.addItem(new AlterationItem("hemming", "22", 100.0, false)); // 100.0 * 1.0 = 100.0

        Order o2 = new Order("ORD2", c, m, true);
        o2.addItem(new AlterationItem("shortening", "23", 200.0, false)); // 200.0 * 1.25 = 250.0

        manager.addOrder(o1);
        manager.addOrder(o2);

        Order duplicate = new Order("ORD1", c, m, false);
        assertThrows(InvalidOrderDataException.class, () -> manager.addOrder(duplicate));

        assertEquals(350.0, manager.calculateTotalRevenue(), 0.001);
    }

    @Test
    public void testTailorAssignmentAndSingleDeliveryCount() throws InvalidOrderDataException {
        Measurements m = new Measurements(90, 72, 96, 60, 140);
        Customer c = new Customer(m, "Nada", "0120", 21);
        Tailor t = new Tailor("Raghad", "0100", 2, "Dresses & Tailoring", 0);

        Order o = new Order("ORD-T1", c, m, false);
        o.addItem(new SuitItem(false, "ITM-1", 500.0, true));
        o.assignTailor(t);

        assertTrue(t.getInfo().contains("Active Orders: 1"));

        o.updateStatus("Delivered");
        assertTrue(t.getInfo().contains("Active Orders: 0"));

        o.updateStatus("Delivered");
        assertTrue(t.getInfo().contains("Active Orders: 0"));
    }

    @Test
    public void testSaveAndLoadOrdersWithItems() throws InvalidOrderDataException, SQLException {
        String testOrderId = "ORD-DB-TEST-1";
        deleteTestOrderFromDb(testOrderId);

        try {
            Measurements m = new Measurements(90, 72, 96, 60, 140);
            Customer c = new Customer(m, "Nada", "01112233445", 1);

            Order o = new Order(testOrderId, c, m, true);
            o.addItem(new DressItem(false, "ITM-DB-21", 350.0, true));
            o.addItem(new AlterationItem("hemming", "ITM-DB-22", 40.0, false));

            OrderDatabaseStorage storage = new OrderDatabaseStorage();
            storage.saveOrders(List.of(o));

            List<Order> loaded = storage.loadOrders();
            Order restored = loaded.stream()
                    .filter(ord -> testOrderId.equals(ord.getOrderId()))
                    .findFirst()
                    .orElse(null);

            assertNotNull(restored);
            assertEquals(testOrderId, restored.getOrderId());
            assertEquals(2, restored.getItems().size());
            assertEquals(o.calculateSubtotal(), restored.calculateSubtotal(), 0.001);
            assertEquals(o.calculateTotalPrice(), restored.calculateTotalPrice(), 0.001);
            assertEquals(o.getTotalEstimatedDays(), restored.getTotalEstimatedDays());
        } finally {
            deleteTestOrderFromDb(testOrderId);
        }
    }
}