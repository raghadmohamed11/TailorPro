
package model;

public class AlterationItem extends GarmentItem{
    private String alterationType;

    public AlterationItem(String alterationType, String itemId, double basePrice, boolean fabricFromShop) {
        super(itemId, basePrice, fabricFromShop);
        this.alterationType = alterationType;
    }

    public String getAlterationType() {
        return alterationType;
    }
    
     @Override
    public double calculatePrice(){
      double total=basePrice;
      if(fabricFromShop){
          total+=200.0;
      }
    return total;
    }
    
    @Override
    public int estimatedDays(){
        return 2;
    }
}
