/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import exception.InvalidOrderDataException;
import java.util.ArrayList;
import java.util.List;
import strategy.*;


/**
 *
 * @author nado7
 */
public class Order{
    private String orderId;
    private Customer customer;
    private Measurements measurements;
    private List<GarmentItem> items;
    private boolean isUrgent;
    private String status;
    private PricingStrategy pricingStrategy;

    public Order(String orderId, Customer customer, Measurements measurements, boolean isUrgent)throws InvalidOrderDataException{
   if(orderId == null ||orderId.trim().isEmpty()){
       throw new InvalidOrderDataException("Order ID cannot be empty.");}
   if (customer == null){
   throw new InvalidOrderDataException("Customer cannot be null.");
   }
   if( measurements == null){
   throw new InvalidOrderDataException("Measurements cannot be null.");
   }
   if (isUrgent) {
    this.pricingStrategy = new UrgentPricing();
} else {
    this.pricingStrategy = new StandardPricing();
}
   this.orderId = orderId.trim();
this.customer = customer;
this.measurements = measurements;
this.isUrgent = isUrgent;
this.items = new ArrayList<>();
this.status = "Pending";
}

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Measurements getMeasurements() {
        return measurements;
    }

    public List<GarmentItem> getItems() {
        return items;
    }

    public boolean isUrgent() {
        return isUrgent;
    }

    public String getStatus() {
        return status;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }
    public void addItem(GarmentItem item) throws InvalidOrderDataException {
    if (item == null) {
        throw new InvalidOrderDataException("Cannot add a null garment item.");
    }
    items.add(item);
}
    public double calculateSubtotal() {
    double subtotal = 0.0;
    for (GarmentItem item : items) {
        subtotal += item.calculatePrice(); 
    }
    return subtotal;
}
    public double calculateTotalPrice() throws InvalidOrderDataException {
    if (pricingStrategy == null) {
        throw new InvalidOrderDataException("Pricing strategy is not set.");
    }
    double subtotal = calculateSubtotal();
    return pricingStrategy.applyPricing(subtotal,isUrgent); 
}
    public int getTotalEstimatedDays() {
    int totalDays = 0;
    for (GarmentItem item : items) {
        totalDays += item.estimatedDays(); 
    }
    return totalDays;
}
    public void updateStatus(String newStatus) throws InvalidOrderDataException {
    if (newStatus == null || newStatus.trim().isEmpty()) {
        throw new InvalidOrderDataException("Order status cannot be empty.");
    }
    this.status = newStatus.trim();
}

public void setUrgent(boolean isUrgent) {
    this.isUrgent = isUrgent;
    this.pricingStrategy = isUrgent ? new UrgentPricing() : new StandardPricing();
}
}
