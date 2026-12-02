
package strategy;

public class UrgentPricing implements PricingStrategy {
    @Override
    public double applyPricing(double subtotal,boolean isUrgent){
       return isUrgent? subtotal*1.25:subtotal;
    }
}
