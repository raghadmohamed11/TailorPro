package com.mycompany.tailorpro;

import model.*;
import strategy.*;
import exception.InvalidOrderDataException;
import java.util.List;
import manger.OrderManger;

public class TailorPro {

    public static void main(String[] args) {

        Tailor t1 = new Tailor("Raghad", "0100", 2, "dresses", 0);

        Measurements s1 = new Measurements(90, 72, 96, 60, 140);
        Measurements s2 = new Measurements(80, 22, 55, 70, 100);

        Customer c1 = new Customer(s1, "Nada", "0120", 21);
        Customer c2 = new Customer(s2, "doha", "0101", 22);

        OrderManger manager = new OrderManger();

        GarmentItem[] items = new GarmentItem[4];
        items[0] = new SuitItem(false, "11", 500, true);
        items[1] = new AlterationItem("shortening", "12", 50, false);
        items[2] = new DressItem(false, "13", 400, true);
        items[3] = new EveningDress(true, true, "14", 800, true);

        double subtotal = 0.0;
        for (GarmentItem item : items) {
            double itemPrice = item.calculatePrice();
            subtotal += itemPrice;
            System.out.println(item.getItemInfo());
            System.out.println("Days needed: " + item.estimatedDays());
            System.out.println("Item final price: " + itemPrice);
        }
        System.out.println("Subtotal of all items: " + subtotal);

        PricingStrategy strategy = new StandardPricing();
        System.out.println("Standard pricing (normal): " + strategy.applyPricing(subtotal, false));

        strategy = new UrgentPricing();
        System.out.println("Urgent pricing (urgent): " + strategy.applyPricing(subtotal, true));
        System.out.println("Urgent pricing (normal): " + strategy.applyPricing(subtotal, false));

        try {
            Order o1 = new Order("ORD1", c1, s1, false);
            Order o2 = new Order("ORD2", c2, s2, false);

            Order order = new Order("ORD3", c1, s1, false);
            for (GarmentItem item : items) {
                order.addItem(item);
            }
            manager.addOrder(order);

            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Initial status: " + order.getStatus());
            System.out.println("Order subtotal: " + order.calculateSubtotal());
            System.out.println("Order total price: " + order.calculateTotalPrice());
            System.out.println("Estimated days: " + order.getTotalEstimatedDays());

            order.updateStatus("In Progress");
            System.out.println("Updated status: " + order.getStatus());

            o1.addItem(new DressItem(false, "21", 350, true));
            o1.addItem(new AlterationItem("hemming", "22", 40, false));

            manager.addOrder(o2);
            manager.addOrder(o1);
            System.out.println("Orders added successfully");

            Order found = manager.findOrderById("ORD1");
            if (found != null) {
                System.out.println("Order found: " + found.getOrderId() + " - status: " + found.getStatus());
            } else {
                System.out.println("No order found with ID: ORD1");
            }

            manager.updateOrderStatus("ORD2", "Delivered");
            Order updatedOrder = manager.findOrderById("ORD2");
            if (updatedOrder != null) {
                System.out.println("Updated status for ORD2: " + updatedOrder.getStatus());
            }

            List<Order> urgentOrders = manager.getUrgentOrders();
            System.out.println("Urgent orders count: " + urgentOrders.size());

            List<Order> pendingOrders = manager.getOrdersByStatus("pending");
            System.out.println("Pending orders count: " + pendingOrders.size());

            System.out.println("Total revenue: " + manager.calculateTotalRevenue());

        } catch (InvalidOrderDataException e) {
            System.out.println("Order error: " + e.getMessage());
        }
    }
}
