
package model;

public class SuitItem extends GarmentItem {
    private boolean threePiece;

    public SuitItem(boolean threePiece, String itemId, double basePrice, boolean fabricFromShop) {
        super(itemId, basePrice, fabricFromShop);
        this.threePiece = threePiece;
    }

    public boolean isThreePiece() {
        return threePiece;
    }
    
    @Override
    public double calculatePrice(){
      double total=basePrice;
      if(threePiece){
          total+=400.0;}
      if (fabricFromShop){ 
            total += 200.0;}
      
     return total;
    }
    
    @Override
    public int estimatedDays(){
        return threePiece ? 9 : 7;
    }
}
