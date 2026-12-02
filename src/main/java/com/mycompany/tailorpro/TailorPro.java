
package com.mycompany.tailorpro;

import model.*;
import strategy.*;

public class TailorPro {

    public static void main(String[] args) {
       Tailor t1=new Tailor("Raghad","0100",2,"dresses",0);
    
        
       Measurements m1 =new Measurements(90,72,96,60,140);
      
   
        Customer c1 = new Customer(m1,"Nada","0120",21);
        
        
        Measurements m2 =new Measurements(80,22,55,70,100);
      
        
        GarmentItem items[]=new GarmentItem[4];
        items[0]=new SuitItem(false,"11",500,true);
        items[1]=new AlterationItem("shortening","12",50,false);
        items[2]=new DressItem(false,"13",400,true);
        items[3]=new EveningDress(true,true,"14",800,true);
        
        double subtotal=0.0;
        for(GarmentItem item:items){
          double itemPrice=item.calculatePrice();
          subtotal+=itemPrice;
            System.out.println(item.getItemInfo());
            System.out.println(item.estimatedDays());
            System.out.println("item final Price:"+itemPrice);
        }
         System.out.println("Total Price:"+subtotal);
         
       PricingStrategy strategy;  
       strategy=new StandardPricing();
        System.out.println(strategy.applyPricing(subtotal, false));
        
        strategy=new UrgentPricing();
         System.out.println(strategy.applyPricing(subtotal, true));
         System.out.println(strategy.applyPricing(subtotal, false));
    }
}
