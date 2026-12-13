package com.mycompany.tailorpro;

import exception.InvalidOrderDataException;
import java.util.List;
import manager.OrderManager;
import model.*;
import persistence.OrderFileStorage;
import strategy.*;

public class TailorPro {

    private static void printTailorSummary(Tailor tailor) {
        System.out.println("Tailor #" + tailor.getId()
                + " | " + tailor.getInfo());
    }

    private static void printCustomerSummary(Customer customer) {
        System.out.println("Customer #" + customer.getId()
                + " | " + customer.getInfo());
    }

    private static void printGarmentLine(GarmentItem item) {
        System.out.println("   - Type: " + item.getClass().getSimpleName()
                + " | " + item.getItemInfo()
                + " | Days: " + item.estimatedDays()
                + " | Price: " + item.calculatePrice());
    }

    private static void printOrderSummary(Order order) throws InvalidOrderDataException {
        Customer customer = order.getCustomer();
        Tailor assigned = order.getAssignedTailor();
        String tailorName = (assigned != null) ? assigned.getName() : "Unassigned";
        String urgencyLabel = order.isUrgent() ? "URGENT (+25%)" : "NORMAL";

        System.out.println("--------------------------------------------------");
        System.out.println("Order: " + order.getOrderId()
                + " | Priority: " + urgencyLabel
                + " | Status: " + order.getStatus()
                + " | Tailor: " + tailorName);
        System.out.println("Customer: " + customer.getName()
                + " (ID: " + customer.getId()
                + ", Phone: " + customer.getPhoneNum() + ")");
        System.out.println("Order Measurements: " + order.getMeasurements());
        System.out.println("Garments (" + order.getItems().size() + "):");

        for (GarmentItem item : order.getItems()) {
            printGarmentLine(item);
        }

        System.out.println("Subtotal: " + order.calculateSubtotal()
                + " | Final Price: " + order.calculateTotalPrice()
                + " | Total Estimated Days: " + order.getTotalEstimatedDays());
    }

    private static void runExceptionChecks(OrderManager manager, Customer nada, Measurements mNada) {
        System.out.println("\n=== 7. InvalidOrderDataException Checks ===");

        try {
            manager.findOrderById("ORD-MISSING");
            System.out.println("FAIL: Expected exception for missing order ID.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Missing ID] " + e.getMessage());
        }

        try {
            Order duplicate = new Order("ORD1", nada, mNada, false);
            manager.addOrder(duplicate);
            System.out.println("FAIL: Expected exception for duplicate order ID.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Duplicate ID] " + e.getMessage());
        }

        try {
            manager.updateOrderStatus("ORD-MISSING", "Delivered");
            System.out.println("FAIL: Expected exception when updating missing order.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Update Missing Order] " + e.getMessage());
        }

        try {
            manager.addOrder(null);
            System.out.println("FAIL: Expected exception for null order.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Null Order] " + e.getMessage());
        }

        try {
            Order checkOrder = new Order("ORD-CHECK", nada, mNada, false);
            checkOrder.addItem(null);
            System.out.println("FAIL: Expected exception for null garment item.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Null Item] " + e.getMessage());
        }

        try {
            Order checkTailor = new Order("ORD-TAILOR", nada, mNada, false);
            checkTailor.assignTailor(null);
            System.out.println("FAIL: Expected exception for null tailor.");
        } catch (InvalidOrderDataException e) {
            System.out.println("[PASS - Null Tailor] " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Tailor & Customers ===");
        Tailor tailor = new Tailor("Raghad", "0100", 2, "Dresses & Tailoring", 0);

        Measurements mNada = null;
        try {
            mNada = new Measurements(90, 72, 96, 60, 140);
        } catch (InvalidOrderDataException ex) {
            System.getLogger(TailorPro.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        Measurements mDoha = null;
        try {
            mDoha = new Measurements(80, 22, 55, 70, 100);
        } catch (InvalidOrderDataException ex) {
            System.getLogger(TailorPro.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        Customer nada = new Customer(mNada, "Nada", "0120", 21);
        Customer doha = new Customer(mDoha, "Doha", "0101", 22);

        printTailorSummary(tailor);
        printCustomerSummary(nada);
        printCustomerSummary(doha);

        System.out.println("\n=== 2. Garment Catalog & Polymorphism ===");
        GarmentItem[] catalog = {
            new SuitItem(false, "ITM-11", 500, true),
            new AlterationItem("shortening", "ITM-12", 50, false),
            new DressItem(false, "ITM-13", 400, true),
            new EveningDress(true, true, "ITM-14", 800, true)
        };

        double catalogSubtotal = 0.0;
        for (GarmentItem item : catalog) {
            printGarmentLine(item);
            catalogSubtotal += item.calculatePrice();
        }
        System.out.println("Catalog Sample Subtotal: " + catalogSubtotal);

        System.out.println("\n=== 3. Pricing Strategies & Dynamic Urgency Toggle ===");
        PricingStrategy standardStrategy = new StandardPricing();
        PricingStrategy urgentStrategy = new UrgentPricing();
        System.out.println("Standard pricing (" + catalogSubtotal + "): " + standardStrategy.applyPricing(catalogSubtotal));
        System.out.println("Urgent pricing +25% (" + catalogSubtotal + "): " + urgentStrategy.applyPricing(catalogSubtotal));

        OrderManager manager = new OrderManager();

        try {
            System.out.println("\n=== 4. Orders & Tailor Workload ===");

            Order ord1 = new Order("ORD1", nada, mNada, false);
            ord1.addItem(new DressItem(false, "ITM-21", 350, true));
            ord1.addItem(new AlterationItem("hemming", "ITM-22", 40, false));
            ord1.assignTailor(tailor);

            Order ord2 = new Order("ORD2", doha, mDoha, true);
            ord2.addItem(new AlterationItem("fitting", "ITM-23", 100, false));
            ord2.addItem(new EveningDress(true, false, "ITM-24", 700, true));
            ord2.assignTailor(tailor);

            Order ord3 = new Order("ORD3", nada, mNada, false);
            ord3.addItem(new SuitItem(false, "ITM-25", 500, true));
            ord3.addItem(new DressItem(true, "ITM-26", 450, false));
            ord3.assignTailor(tailor);

            Order[] batch = {ord1, ord2, ord3};
            for (Order order : batch) {
                manager.addOrder(order);
            }

            System.out.println("After assigning 3 orders -> " + tailor.getInfo());

            double beforeUrgentToggle = ord3.calculateTotalPrice();
            ord3.setUrgent(true);
            System.out.println("ORD3 toggled to URGENT: Total changed from "
                    + beforeUrgentToggle + " to " + ord3.calculateTotalPrice());

            ord3.updateStatus("In Progress");
            manager.updateOrderStatus("ORD2", "Delivered");
            manager.updateOrderStatus("ORD2", "Delivered");

            System.out.println("After delivering ORD2 -> " + tailor.getInfo()
                    + " | Total Orders Handled: " + manager.getAllOrders().size());

            for (Order order : manager.getAllOrders()) {
                printOrderSummary(order);
            }

            System.out.println("\n=== 5. Manager Queries & Revenue ===");
            System.out.println("Urgent orders: " + manager.getUrgentOrders().size());
            System.out.println("Pending orders: " + manager.getOrdersByStatus("Pending").size());
            System.out.println("In Progress orders: " + manager.getOrdersByStatus("In Progress").size());
            System.out.println("Delivered orders: " + manager.getOrdersByStatus("Delivered").size());
            System.out.println("Total Revenue: " + manager.calculateTotalRevenue());

            System.out.println("\n=== 6. File Persistence (Save & Load into Fresh Manager) ===");
            String filePath = "orders.txt";
            OrderFileStorage storage = new OrderFileStorage();
            storage.saveOrders(manager.getAllOrders(), filePath);

            OrderManager restoredManager = new OrderManager();
            List<Order> loadedOrders = storage.loadOrders(filePath);
            for (Order loaded : loadedOrders) {
                restoredManager.addOrder(loaded);
            }

            System.out.println("Loaded orders count: " + restoredManager.getAllOrders().size()
                    + " | Restored Revenue: " + restoredManager.calculateTotalRevenue());
            for (Order loaded : restoredManager.getAllOrders()) {
                System.out.println("Loaded -> ID: " + loaded.getOrderId()
                        + " | Customer: " + loaded.getCustomer().getName()
                        + " | Urgent: " + loaded.isUrgent()
                        + " | Status: " + loaded.getStatus()
                        + " | Items: " + loaded.getItems().size()
                        + " | Subtotal: " + loaded.calculateSubtotal()
                        + " | Total: " + loaded.calculateTotalPrice()
                        + " | Days: " + loaded.getTotalEstimatedDays());
            }

        } catch (InvalidOrderDataException e) {
            System.out.println("Order processing error: " + e.getMessage());
        }

        runExceptionChecks(manager, nada, mNada);
    }
}