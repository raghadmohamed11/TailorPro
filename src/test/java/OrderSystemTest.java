

/**
 *
 * @author nado7
 */

import exception.InvalidOrderDataException;
import manager.OrderManager;
import model.*;
import org.junit.jupiter.api.Test;
import strategy.*;
import persistence.OrderFileStorage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderSystemTest {

    @Test
    public void testGarmentItemCalculatePrice() {
        GarmentItem suit = new SuitItem(true, "11", 500.0, true);          // 500 + 400 + 600 = 1500.0
        GarmentItem alteration = new AlterationItem("shortening", "12", 50.0, false); // 50.0
        GarmentItem dress = new DressItem(true, "13", 400.0, false);       // 400 + 300 = 700.0
        GarmentItem evening = new EveningDress(true, false, "14", 800.0, true); // 800 + 600 + 100 = 1500.0

        assertEquals(1500.0, suit.calculatePrice(), 0.001);
        assertEquals(50.0, alteration.calculatePrice(), 0.001);
        assertEquals(700.0, dress.calculatePrice(), 0.001);
        assertEquals(1500.0, evening.calculatePrice(), 0.001);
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
    public void testSaveAndLoadOrdersWithItems() throws InvalidOrderDataException {
        Measurements m = new Measurements(90, 72, 96, 60, 140);
        Customer c = new Customer(m, "Nada", "0120", 21);

        Order o = new Order("ORD-P1", c, m, true);
        o.addItem(new DressItem(false, "ITM-21", 350.0, true));
        o.addItem(new AlterationItem("hemming", "ITM-22", 40.0, false));

        String testFile = "test_orders_temp.txt";
        OrderFileStorage storage = new OrderFileStorage();
        storage.saveOrders(List.of(o), testFile);

        List<Order> loaded = storage.loadOrders(testFile);
        assertEquals(1, loaded.size());

        Order restored = loaded.get(0);
        assertEquals("ORD-P1", restored.getOrderId());
        assertEquals(2, restored.getItems().size());
        assertEquals(o.calculateSubtotal(), restored.calculateSubtotal(), 0.001);
        assertEquals(o.calculateTotalPrice(), restored.calculateTotalPrice(), 0.001);
        assertEquals(o.getTotalEstimatedDays(), restored.getTotalEstimatedDays());

        new java.io.File(testFile).delete();
    }
    
}
    

