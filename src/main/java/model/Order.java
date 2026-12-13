

package model;
import exception.InvalidOrderDataException;
import java.util.ArrayList;
import java.util.List;
import strategy.*;

public class Order{
    private String orderId;
    private Customer customer;
    private Measurements measurements;
    private List<GarmentItem> items;
    private boolean isUrgent;
    private String status;
    private PricingStrategy pricingStrategy;
    private Tailor assignedTailor;
    private boolean completed=false;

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
    return pricingStrategy.applyPricing(subtotal); 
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
    if("Delivered".equalsIgnoreCase(this.status)&&this.assignedTailor!=null&&!this.completed){
       this.assignedTailor.completeOrder();
       this.completed=true;
    }
}

public void setUrgent(boolean isUrgent) {
    this.isUrgent = isUrgent;
    this.pricingStrategy = isUrgent ? new UrgentPricing() : new StandardPricing();
}

    public Tailor getAssignedTailor() {
        return assignedTailor;
    }
    
    public void assignTailor(Tailor tailor)throws InvalidOrderDataException{
        if(tailor==null){
            throw new InvalidOrderDataException("Tailor can't be null");
        }
        if(this.assignedTailor!=null&&this.assignedTailor!=tailor){
           this.assignedTailor.completeOrder();
        }
        if(this.assignedTailor!=tailor){
            this.assignedTailor=tailor;
            tailor.assignOrder();
        }
    }


}

