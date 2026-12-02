
package model;

public class DressItem extends GarmentItem {
    protected boolean specialDesign;

    public DressItem(boolean specialDesign, String itemId, double basePrice, boolean fabricFromShop) {
        super(itemId, basePrice, fabricFromShop);
        this.specialDesign = specialDesign;
    }

    public boolean isSpecialDesign() {
        return specialDesign;
    }
    
    @Override
    public double calculatePrice(){
        double total=basePrice;
        if(specialDesign){
          total+=300.0;}
      if (fabricFromShop){ 
            total += 600.0;}
     
     return total;
    }
    
     @Override
    public int estimatedDays(){
        return specialDesign ? 8 : 6;
    }
}
