
package strategy;

public class UrgentPricing implements PricingStrategy {
    @Override
    public double applyPricing(double subtotal){
       return subtotal*1.25;
    }
}
