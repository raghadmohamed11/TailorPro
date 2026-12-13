package com.mycompany.tailorpro;

import exception.InvalidOrderDataException;
import java.util.ArrayList;
import java.util.List;
import manager.OrderManager;
import model.*;
import persistence.OrderFileStorage;

public class TailorPro {

    private static void printShopRoster(List<Tailor> tailors, List<Customer> customers) {
        System.out.println("=== 1. Shop Tailors & Customers ===");
        System.out.println("Tailors:");
        for (Tailor t : tailors) {
            System.out.println("  - #" + t.getId() + " | " + t.getInfo());
        }

        System.out.println("Customers:");
        for (Customer c : customers) {
            System.out.println("  - #" + c.getId() + " | " + c.getInfo());
        }
    }

    private static void printTailorAssignments(List<Tailor> tailors, List<Order> orders) {
        System.out.println("\n=== 2. Tailor Order Assignments ===");
        for (Tailor t : tailors) {
            List<String> assignedOrders = new ArrayList<>();
            int activeCount = 0;

            for (Order o : orders) {
                if (o.getAssignedTailor() != null && o.getAssignedTailor().getId() == t.getId()) {
                    assignedOrders.add(o.getOrderId() + " [" + o.getStatus() + "]");
                    if (!"Delivered".equalsIgnoreCase(o.getStatus())) {
                        activeCount++;
                    }
                }
            }

            String ordersText = assignedOrders.isEmpty()
                    ? "No assigned orders"
                    : String.join(", ", assignedOrders);

            System.out.println("  - Tailor #" + t.getId() + " " + t.getName()
                    + " | Total Assigned: " + assignedOrders.size()
                    + " | Active Orders: " + activeCount
                    + " | Orders: " + ordersText);
        }
    }

    private static void printOrderDetails(Order order) throws InvalidOrderDataException {
        String tailorName = (order.getAssignedTailor() != null)
                ? order.getAssignedTailor().getName()
                : "Unassigned";
        String priority = order.isUrgent() ? "URGENT (+25%)" : "NORMAL";

        System.out.println("--------------------------------------------------");
        System.out.println("Order #" + order.getOrderId()
                + " | Customer: #" + order.getCustomer().getId() + " " + order.getCustomer().getName()
                + " (Phone: " + order.getCustomer().getPhoneNum() + ")");
        System.out.println("Status: " + order.getStatus()
                + " | Priority: " + priority
                + " | Tailor: " + tailorName);
        System.out.println("Measurements: " + order.getMeasurements());
        System.out.println("Estimated Duration: " + order.getTotalEstimatedDays() + " days");
        System.out.println("Garments (" + order.getItems().size() + "):");

        for (GarmentItem item : order.getItems()) {
            System.out.println("   * [" + item.getClass().getSimpleName() + "] "
                    + item.getItemInfo()
                    + " | Days: " + item.estimatedDays()
                    + " | Price: " + item.calculatePrice());
        }

        System.out.println("Subtotal: " + order.calculateSubtotal()
                + " | Final Price: " + order.calculateTotalPrice());
    }

    private static void runExceptionChecks(OrderManager manager, Customer nada, Measurements mNada) {
        System.out.println("\n=== 5. InvalidOrderDataException Checks ===");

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
        // Initialize tailors (#1 Raghad for dresses/evening wear, #2 Sara for suits/alterations)
        Tailor raghad = new Tailor("Raghad", "01001122334", 1, "Dresses & Evening Wear", 0);
        Tailor sara = new Tailor("Sara", "01005566778", 2, "Suits & Alterations", 0);
        List<Tailor> tailors = List.of(raghad, sara);

        // Initialize customer measurements (#1 Nada, #2 Doha, #3 Mariam, #4 Salma)
        Measurements mNada = null;
        Measurements mDoha = null;
        Measurements mMariam = null;
        Measurements mSalma = null;
        try {
            mNada = new Measurements(90, 72, 96, 60, 140);
            mDoha = new Measurements(86, 68, 94, 58, 135);
            mMariam = new Measurements(94, 76, 100, 62, 145);
            mSalma = new Measurements(88, 70, 95, 59, 138);
        } catch (InvalidOrderDataException ex) {
            System.out.println("Invalid measurements: " + ex.getMessage());
            return;
        }

        Customer nada = new Customer(mNada, "Nada", "01112233445", 1);
        Customer doha = new Customer(mDoha, "Doha", "01223344556", 2);
        Customer mariam = new Customer(mMariam, "Mariam", "01098765432", 3);
        Customer salma = new Customer(mSalma, "Salma", "01554433221", 4);
        List<Customer> customers = List.of(nada, doha, mariam, salma);

        printShopRoster(tailors, customers);

        OrderManager manager = new OrderManager();

        try {
            // Order 1: Single special-design dress for Nada -> Raghad (#1)
            Order ord1 = new Order("ORD1", nada, mNada, false);
            ord1.addItem(new DressItem(true, "ITM-101", 400, true));
            ord1.assignTailor(raghad);

            // Order 2: Evening dress + standard dress for Doha -> Raghad (#1)
            Order ord2 = new Order("ORD2", doha, mDoha, true);
            ord2.addItem(new EveningDress(true, true, "ITM-102", 800, true));
            ord2.addItem(new DressItem(false, "ITM-103", 350, false));
            ord2.assignTailor(raghad);

            // Order 3: Single three-piece suit for Mariam -> Sara (#2)
            Order ord3 = new Order("ORD3", mariam, mMariam, false);
            ord3.addItem(new SuitItem(true, "ITM-104", 650, true));
            ord3.assignTailor(sara);

            // Order 4: Two alterations + a two-piece suit for Salma -> Sara (#2)
            Order ord4 = new Order("ORD4", salma, mSalma, true);
            ord4.addItem(new AlterationItem("shortening", "ITM-105", 50, false));
            ord4.addItem(new AlterationItem("waist fitting", "ITM-106", 70, false));
            ord4.addItem(new SuitItem(false, "ITM-107", 500, true));
            ord4.assignTailor(sara);

            manager.addOrder(ord1);
            manager.addOrder(ord2);
            manager.addOrder(ord3);
            manager.addOrder(ord4);

            // Update order statuses to reflect realistic shop progress
            manager.updateOrderStatus("ORD2", "Delivered");
            manager.updateOrderStatus("ORD3", "In Progress");

            printTailorAssignments(tailors, manager.getAllOrders());

            System.out.println("\n=== 3. Order Details ===");
            for (Order order : manager.getAllOrders()) {
                printOrderDetails(order);
            }

            System.out.println("\n=== 4. Shop Summary & File Persistence ===");
            System.out.println("Total Orders: " + manager.getAllOrders().size()
                    + " | Urgent: " + manager.getUrgentOrders().size()
                    + " | Pending: " + manager.getOrdersByStatus("Pending").size()
                    + " | In Progress: " + manager.getOrdersByStatus("In Progress").size()
                    + " | Delivered: " + manager.getOrdersByStatus("Delivered").size());
            System.out.println("Total Revenue: " + manager.calculateTotalRevenue());

            // Persist orders to orders.txt and verify loading
            String filePath = "orders.txt";
            OrderFileStorage storage = new OrderFileStorage();
            storage.saveOrders(manager.getAllOrders(), filePath);

            List<Order> loadedOrders = storage.loadOrders(filePath);
            System.out.println("Saved to " + filePath + " and loaded " + loadedOrders.size() + " orders.");

        } catch (InvalidOrderDataException e) {
            System.out.println("Order processing error: " + e.getMessage());
        }

        runExceptionChecks(manager, nada, mNada);
    }
}