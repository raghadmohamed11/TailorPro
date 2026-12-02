
package strategy;

public class StandardPricing implements PricingStrategy {
    @Override
     public double applyPricing(double subtotal,boolean isUrgent){
         return subtotal;
     }
}
