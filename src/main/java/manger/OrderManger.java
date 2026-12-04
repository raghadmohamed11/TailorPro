/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package manger;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import exception.InvalidOrderDataException;

/**
 *
 * @author nado7
 */
public class OrderManger {
    private List<Order> orders;

    public OrderManger(){
        this.orders = new ArrayList<>();
    }
    public void addOrder(Order order) throws InvalidOrderDataException{
      if(order == null){
      throw new InvalidOrderDataException("Order cannot be null");
      }
      for(Order existingOrder : orders){
      if(existingOrder.getOrderId().equalsIgnoreCase(order.getOrderId())) {
          throw new InvalidOrderDataException("Order ID already exists: " + order.getOrderId());
      }
      
      }
      orders.add(order);
          
      }
    
     public Order findOrderById(String orderId) throws InvalidOrderDataException {
     for(Order order : orders){
      if (order.getOrderId().equalsIgnoreCase(orderId)){
      return order;
      }
      }
         throw new InvalidOrderDataException("Order not found with ID: " + orderId);
    }
     public void updateOrderStatus(String orderId,String newstatus) throws InvalidOrderDataException{
         Order order =findOrderById(orderId);
         order.updateStatus(newstatus);
        }
      public List<Order> getOrdersByStatus(String status){
      List <Order> result = new ArrayList<>();
      for(Order order :orders){
      if (order.getStatus() != null && order.getStatus().equalsIgnoreCase(status)){
          result.add(order);
      }
     }
         return result;      
      }
       public List<Order> getUrgentOrders(){
        List <Order> result = new ArrayList<>();
        for(Order order : orders){
        if(order.IsUrgent()){
        result.add(order);
        }
        }
       return result;
       }
       public double calculateTotalRevenue() throws InvalidOrderDataException {
       double total= 0.0;
       for(Order order : orders){
       total +=order.calculateTotalPrice();
       }
       return total;
       } 
       public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }
     }
    
    
    
    
    
    
    
    
    

