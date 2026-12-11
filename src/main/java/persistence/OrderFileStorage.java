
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
    public void saveOrders(List<Order> orders, String filePath){
        if(orders==null){
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))){
            for (Order order : orders){
                Customer c=order.getCustomer();
                Measurements m = order.getMeasurements();
                String line = order.getOrderId() + ";"
        + c.getName() + ";"
        + c.getPhoneNum() + ";"
        + order.IsUrgent() + ";"
        + order.getStatus();
         bw.write(line);
         bw.newLine();
            }
        }catch (IOException e){
            System.out.println("Error saving orders: " + e.getMessage());
            
        }
        
    }
    
    public List<Order> loadOrders(String filePath){
        List<Order> loadedOrders = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()){
            return loadedOrders;
        }
    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 5) {
                    continue;
                }
                String orderId = parts[0].trim();
                String custName = parts[1].trim();
                String custPhoneNum = parts[2].trim();
                boolean isUrgent = Boolean.parseBoolean(parts[3].trim());
                String status = parts[4].trim();

                try {
                    Measurements m1 = new Measurements(0.0, 0.0, 0.0, 0.0, 0.0);
                    Customer c1 = new Customer(m1, custName, custPhoneNum, 0);
                    Order o1 = new Order(orderId, c1, m1, isUrgent);
                    o1.updateStatus(status);
                    loadedOrders.add(o1);
                } catch (InvalidOrderDataException e) {
                    System.out.println("Skipping invalid order line: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }

        return loadedOrders;
     }}

    

