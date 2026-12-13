package persistence;

import java.io.File;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.FileWriter;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import exception.InvalidOrderDataException;
import model.*;

public class OrderFileStorage {

    public void saveOrders(List<Order> orders, String filePath) {
        if (orders == null) {
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Order order : orders) {
                Customer c = order.getCustomer();
                Measurements m = order.getMeasurements();

                String line = order.getOrderId() + ";"
                        + c.getName() + ";"
                        + c.getPhoneNum() + ";"
                        + c.getId() + ";"
                        + m.getChest() + ";"
                        + m.getWaist() + ";"
                        + m.getHip() + ";"
                        + m.getSleeve() + ";"
                        + m.getLength() + ";"
                        + order.IsUrgent() + ";"
                        + order.getStatus();

                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving orders: " + e.getMessage());
        }
    }

    public List<Order> loadOrders(String filePath) {
        List<Order> loadedOrders = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return loadedOrders;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 11) {
                    continue;
                }

                try {
                    String orderId = parts[0].trim();
                    String custName = parts[1].trim();
                    String custPhoneNum = parts[2].trim();
                    int custId = Integer.parseInt(parts[3].trim());

                    double chest = Double.parseDouble(parts[4].trim());
                    double waist = Double.parseDouble(parts[5].trim());
                    double hip = Double.parseDouble(parts[6].trim());
                    double sleeve = Double.parseDouble(parts[7].trim());
                    double length = Double.parseDouble(parts[8].trim());

                    boolean isUrgent = Boolean.parseBoolean(parts[9].trim());
                    String status = parts[10].trim();

                    Measurements m1 = new Measurements(chest, waist, hip, sleeve, length);
                    Customer c1 = new Customer(m1, custName, custPhoneNum, custId);
                    Order o1 = new Order(orderId, c1, m1, isUrgent);
                    o1.updateStatus(status);
                    loadedOrders.add(o1);
                } catch (InvalidOrderDataException | NumberFormatException e) {
                    System.out.println("Skipping invalid order line: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }

        return loadedOrders;
    }
}