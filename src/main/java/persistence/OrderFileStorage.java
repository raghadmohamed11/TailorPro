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

                String orderPart  = order.getOrderId() + ";"
                        + c.getName() + ";"
                        + c.getPhoneNum() + ";"
                        + c.getId() + ";"
                        + m.getChest() + ";"
                        + m.getWaist() + ";"
                        + m.getHip() + ";"
                        + m.getSleeve() + ";"
                        + m.getLength() + ";"
                        + order.isUrgent() + ";"
                        + order.getStatus();
                
               
                
String itemsPart = serializeItems(order.getItems());

                bw.write(orderPart + "|" + itemsPart);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving orders: " + e.getMessage());
        }
    }

    private String serializeItems(List<GarmentItem> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        List<String> serialized = new ArrayList<>();
        for (GarmentItem item : items) {
            if (item == null) {
                continue;
            }
            String common = item.getItemId() + ","
                    + item.getBasePrice() + ","
                    + item.isFabricFromShop();

            if (item instanceof EveningDress) {
                EveningDress ed = (EveningDress) item;
                serialized.add("EVENING_DRESS," + common + "," + ed.isLined() + "," + ed.isSpecialDesign());
            } else if (item instanceof DressItem) {
                DressItem di = (DressItem) item;
                serialized.add("DRESS," + common + "," + di.isSpecialDesign());
            } else if (item instanceof SuitItem) {
                SuitItem si = (SuitItem) item;
                serialized.add("SUIT," + common + "," + si.isThreePiece());
            } else if (item instanceof AlterationItem) {
                AlterationItem ai = (AlterationItem) item;
                serialized.add("ALTERATION," + common + "," + ai.getAlterationType());
            }
        }
        return String.join("#", serialized);
    }

    public List<Order> loadOrders(String filePath) {
        List<Order> loadedOrders = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return loadedOrders;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] mainParts = line.split("\\|", -1);
                String[] parts = mainParts[0].split(";");
                if (parts.length < 11) {
                    System.out.println("Skipping incomplete order at line " + lineNumber);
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

                    String itemsPart = (mainParts.length > 1) ? mainParts[1].trim() : "";
                    deserializeAndAddItems(o1, itemsPart);

                    loadedOrders.add(o1);
                } catch (InvalidOrderDataException | IllegalArgumentException e) {
                    System.out.println("Skipping invalid order at line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }

        return loadedOrders;
    }

    private void deserializeAndAddItems(Order order, String itemsPart) throws InvalidOrderDataException {
        if (itemsPart == null || itemsPart.trim().isEmpty()) {
            return;
        }
        String[] rawItems = itemsPart.split("#");
        for (String rawItem : rawItems) {
            if (rawItem.trim().isEmpty()) {
                continue;
            }
            String[] fields = rawItem.split(",");
            if (fields.length < 5) {
                throw new InvalidOrderDataException("Invalid garment item format: " + rawItem);
            }

            String type = fields[0].trim();
            String itemId = fields[1].trim();
            double basePrice = Double.parseDouble(fields[2].trim());
            boolean fabricFromShop = Boolean.parseBoolean(fields[3].trim());

            switch (type) {
                case "EVENING_DRESS":
                    if (fields.length < 6) {
                        throw new InvalidOrderDataException("Missing fields for EveningDress: " + rawItem);
                    }
                    boolean lined = Boolean.parseBoolean(fields[4].trim());
                    boolean specialDesignEvening = Boolean.parseBoolean(fields[5].trim());
                    order.addItem(new EveningDress(lined, specialDesignEvening, itemId, basePrice, fabricFromShop));
                    break;

                case "DRESS":
                    boolean specialDesignDress = Boolean.parseBoolean(fields[4].trim());
                    order.addItem(new DressItem(specialDesignDress, itemId, basePrice, fabricFromShop));
                    break;

                case "SUIT":
                    boolean threePiece = Boolean.parseBoolean(fields[4].trim());
                    order.addItem(new SuitItem(threePiece, itemId, basePrice, fabricFromShop));
                    break;

                case "ALTERATION":
                    String alterationType = fields[4].trim();
                    order.addItem(new AlterationItem(alterationType, itemId, basePrice, fabricFromShop));
                    break;

                default:
                    throw new InvalidOrderDataException("Unknown garment item type: " + type);
            }
        }
    }
}