
package model;

public class EveningDress extends DressItem {
    private boolean lined;

    public EveningDress(boolean lined, boolean specialDesign, String itemId, double basePrice, boolean fabricFromShop) {
        super(specialDesign, itemId, basePrice, fabricFromShop);
        this.lined = lined;
    }

    public boolean isLined() {
        return lined;
    }

 

     @Override
    public double calculatePrice() {
      double total=super.calculatePrice();
      if(lined){
         total+=100;
      }
      return total;
    }

   

    @Override
    public int estimatedDays() {
        return lined ? super.estimatedDays()+1:super.estimatedDays();
    }
    
    
    
}
