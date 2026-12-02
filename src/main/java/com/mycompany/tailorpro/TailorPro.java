
package com.mycompany.tailorpro;

import model.*;

public class TailorPro {

    public static void main(String[] args) {
       Tailor t1=new Tailor("Raghad","0100",2,"dresses",0);
    
        
       Measurements m1 =new Measurements(90,72,96,60,140);
      
   
        Customer c1 = new Customer(m1,"Nada","0120",21);
        System.out.println(c1.getInfo());
        
        Measurements m2 =new Measurements(80,22,55,70,100);
        c1.updateMeasurements(m2);
        System.out.println("Updated: "+c1.getInfo());
    }
}
