
package model;

 public abstract class GarmentItem {
    protected String itemId;
    protected double basePrice;
    protected boolean fabricFromShop;

    public GarmentItem(String itemId, double basePrice, boolean fabricFromShop) {
        this.itemId = itemId;
        this.basePrice = basePrice;
        this.fabricFromShop = fabricFromShop;
    }
    
    public abstract double calculatePrice();
    public abstract int estimatedDays();
    
    public String getItemInfo(){
        return "Item ID: " + itemId + ", Base Price: " + basePrice + ", Shop Fabric: " + fabricFromShop;
    }

    public String getItemId() {
        return itemId;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public boolean isFabricFromShop() {
        return fabricFromShop;
    }
    
    
}
