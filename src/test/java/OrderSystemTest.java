/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nado7
 */

    import exception.InvalidOrderDataException;
import manger.OrderManger;
import model.AlterationItem;
import model.Customer;
import model.DressItem;
import model.EveningDress;
import model.GarmentItem;
import model.Measurements;
import model.Order;
import model.SuitItem;
import org.junit.jupiter.api.Test;
import strategy.PricingStrategy;
import strategy.StandardPricing;
import strategy.UrgentPricing;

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

        assertEquals(1000.0, standard.applyPricing(1000.0, false), 0.001);
        assertEquals(1250.0, urgent.applyPricing(1000.0, true), 0.001);
        assertEquals(1000.0, urgent.applyPricing(1000.0, false), 0.001);
    }

    @Test
    public void testOrderMangerAddDuplicateAndRevenue() throws InvalidOrderDataException {
        OrderManger manager = new OrderManger();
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
}
    

