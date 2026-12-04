
package com.mycompany.tailorpro;

import model.*;
import strategy.*;
import exception.InvalidOrderDataException;
import java.util.ArrayList;
import java.util.List;
import manger.OrderManger;


public class TailorPro {

    public static void main(String[] args) throws InvalidOrderDataException{
       Tailor t1=new Tailor("Raghad","0100",2,"dresses",0);
    
        
       Measurements m1 =new Measurements(90,72,96,60,140);
       
       Measurements m2 =new Measurements(80,22,55,70,100);
  
  
  
        Customer c1 = new Customer(m1,"Nada","0120",21);
        
        Customer c2 = new Customer(m2,"doha","0101",22);
        
   
        
        Order o1= new Order("ORD1",c1,m1,false);
        Order o2 =new Order("ORD2",c2,m2,false);
       
        
        OrderManger m = new OrderManger();
      
        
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
         
    try {
    Order order = new Order("ORD-1", c1, m2, false);
    
    
   for (GarmentItem item : items) {
        order.addItem(item);
    }
    m.addOrder(order);

    System.out.println("Order ID: " + order.getOrderId());
    System.out.println("Initial Status: " + order.getStatus());
    System.out.println("Order Subtotal: " + order.calculateSubtotal());
    System.out.println("Order Total Price: " + order.calculateTotalPrice());
    System.out.println("Total Estimated Days: " + order.getTotalEstimatedDays());

    order.updateStatus("In Progress");
    System.out.println("Updated Status: " + order.getStatus());

} catch (InvalidOrderDataException e) {
    System.out.println("Order error: " + e.getMessage());
}
    o1.addItem(new DressItem(false, "21", 350, true));
o1.addItem(new AlterationItem("hemming", "22", 40, false));
  
  m.addOrder(o2);
  m.addOrder(o1);
        System.out.println("orders added successfully");
  
  Order found =m.findOrderById("ORD1");
        System.out.println("order found: " + found.getOrderId() + "- status: " + found.getStatus());
  
  m.updateOrderStatus("ORD2","Delivered");
  Order updatedOrder = m.findOrderById("ORD2");
  System.out.println("Updated status for ORD2: " + updatedOrder.getStatus());
  List<Order> urgentOrders =m.getUrgentOrders();
  System.out.println("Urgent orders count: " + urgentOrders.size());
    
    List<Order> pendingOrders=m.getOrdersByStatus("pending");
    System.out.println("Pending orders count: " + pendingOrders.size());
    double totalRevenue =m.calculateTotalRevenue();
    System.out.println("Total revenue: " + totalRevenue);
    
    
   
    }
}
