
package strategy;

public class StandardPricing implements PricingStrategy {
    @Override
     public double applyPricing(double subtotal){
         return subtotal;
     }
}
