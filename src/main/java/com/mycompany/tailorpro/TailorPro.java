package com.mycompany.tailorpro;

import exception.InvalidOrderDataException;
import java.util.List;
import manger.OrderManger;
import model.AlterationItem;
import model.Customer;
import model.DressItem;
import model.EveningDress;
import model.GarmentItem;
import model.Measurements;
import model.Order;
import model.SuitItem;
import model.Tailor;
import persistence.OrderFileStorage;
import strategy.PricingStrategy;
import strategy.StandardPricing;
import strategy.UrgentPricing;

public class TailorPro {

    public static void main(String[] args) {

        System.out.println("=== 1. Setup Tailor, Measurements & Customers ===");
        Tailor t1 = new Tailor("Raghad", "0100", 2, "dresses", 0);
        t1.assignOrder();
        System.out.println("Tailor info: " + t1.getInfo());

        Measurements s1 = new Measurements(90, 72, 96, 60, 140);
        Measurements s2 = new Measurements(80, 22, 55, 70, 100);

        Customer c1 = new Customer(s1, "Nada", "0120", 21);
        Customer c2 = new Customer(s2, "doha", "0101", 22);
        System.out.println(c1.getInfo());
        System.out.println(c2.getInfo());

        System.out.println("\n=== 2. Garment Items & Polymorphism ===");
        GarmentItem[] items = new GarmentItem[4];
        items[0] = new SuitItem(false, "11", 500, true);
        items[1] = new AlterationItem("shortening", "12", 50, false);
        items[2] = new DressItem(false, "13", 400, true);
        items[3] = new EveningDress(true, true, "14", 800, true);

        double subtotal = 0.0;
        for (GarmentItem item : items) {
            double itemPrice = item.calculatePrice();
            subtotal += itemPrice;
            System.out.println(item.getItemInfo()
                    + " | Days needed: " + item.estimatedDays()
                    + " | Final price: " + itemPrice);
        }
        System.out.println("Subtotal of all items: " + subtotal);

        System.out.println("\n=== 3. Pricing Strategies ===");
        PricingStrategy strategy = new StandardPricing();
        System.out.println("Standard pricing (normal): " + strategy.applyPricing(subtotal, false));
        System.out.println("Standard pricing (urgent flag passed): " + strategy.applyPricing(subtotal, true));

        strategy = new UrgentPricing();
        System.out.println("Urgent pricing (urgent): " + strategy.applyPricing(subtotal, true));
        System.out.println("Urgent pricing (normal): " + strategy.applyPricing(subtotal, false));

        System.out.println("\n=== 4. Orders & OrderManger Operations ===");
        OrderManger manager = new OrderManger();

        try {
            Order o1 = new Order("ORD1", c1, s1, false);
            o1.addItem(new DressItem(false, "21", 350, true));
            o1.addItem(new AlterationItem("hemming", "22", 40, false));

            Order o2 = new Order("ORD2", c2, s2, false);
            o2.addItem(new AlterationItem("fitting", "23", 100, false));

            Order order = new Order("ORD3", c1, s1, false);
            for (GarmentItem item : items) {
                order.addItem(item);
            }

            manager.addOrder(order);
            manager.addOrder(o2);
            manager.addOrder(o1);
            System.out.println("Orders added successfully. Total count: " + manager.getAllOrders().size());

            System.out.println("ORD3 ID: " + order.getOrderId()
                    + " | Initial status: " + order.getStatus()
                    + " | Subtotal: " + order.calculateSubtotal()
                    + " | Total price: " + order.calculateTotalPrice()
                    + " | Estimated days: " + order.getTotalEstimatedDays());

            order.updateStatus("In Progress");
            System.out.println("ORD3 updated status: " + order.getStatus());

            manager.updateOrderStatus("ORD2", "Delivered");
            Order updatedOrder = manager.findOrderById("ORD2");
            System.out.println("Updated order: " + updatedOrder.getOrderId()
                    + " - status: " + updatedOrder.getStatus());

            List<Order> urgentOrders = manager.getUrgentOrders();
            System.out.println("Urgent orders count: " + urgentOrders.size());

            List<Order> pendingOrders = manager.getOrdersByStatus("pending");
            System.out.println("Pending orders count: " + pendingOrders.size());

            System.out.println("Total revenue: " + manager.calculateTotalRevenue());

            System.out.println("\n=== 5. File Persistence (Save & Load) ===");
            String filePath = "orders.txt";
            OrderFileStorage storage = new OrderFileStorage();
            storage.saveOrders(manager.getAllOrders(), filePath);

            List<Order> loadedFromFile = storage.loadOrders(filePath);
            System.out.println("Loaded orders from file: " + loadedFromFile.size());
            for (Order loaded : loadedFromFile) {
                System.out.println(loaded.getOrderId()
                        + " | Customer: " + loaded.getCustomer().getName()
                        + " | Measurements: " + loaded.getMeasurements()
                        + " | Status: " + loaded.getStatus());
            }

        } catch (InvalidOrderDataException e) {
            System.out.println("Order error: " + e.getMessage());
        }

        System.out.println("\n=== 6. Search & Exception Handling Tests ===");
        try {
            Order found = manager.findOrderById("ORD1");
            System.out.println("Order found: " + found.getOrderId() + " - status: " + found.getStatus());
        } catch (InvalidOrderDataException e) {
            System.out.println("Search failed: " + e.getMessage());
        }

        try {
            Order missing = manager.findOrderById("ORD999");
            System.out.println("Order found: " + missing.getOrderId());
        } catch (InvalidOrderDataException e) {
            System.out.println("Expected exception caught: " + e.getMessage());
        }

        try {
            Order duplicate = new Order("ORD1", c1, s1, false);
            manager.addOrder(duplicate);
        } catch (InvalidOrderDataException e) {
            System.out.println("Expected duplicate exception caught: " + e.getMessage());
        }
    }
}
