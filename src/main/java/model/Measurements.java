
package model;

public class Measurements {
    private double chest;
    private double waist;
    private double hip;
    private double sleeve;
    private double length;

  public Measurements(double chest, double waist, double hip, double sleeve, double length) {
       setChest(chest);
       setWaist(waist);
       setHip(hip);
       setSleeve(sleeve);
       setLength(length);
       
       
    }
 
  private boolean isValid(double value){
      return value>0;
  }

    public void setChest(double chest) {
        if(isValid(chest)){
        this.chest = chest;}
        else{
         System.out.println("Invalid chest measurment");
        }
        
    }
    
   public void setWaist(double waist) {
        if(isValid(waist)){
        this.waist=waist ;}
        else{
         System.out.println("Invalid waist measurement");
        }  
    }
   
   public void setHip(double hip) {
        if(isValid(hip)){
        this.hip=hip;}
        else{
         System.out.println("Invalid hip measurement");
        }
        
    }
  
   public void setSleeve(double sleeve) {
        if(isValid(sleeve)){
        this.sleeve=sleeve;}
        else{
         System.out.println("Invalid sleeve measurement");
        }
        
    }
   public void setLength(double length) {
        if(isValid(length)){
        this.length=length;}
        else{
         System.out.println("Invalid length measurement");
        }
        
    }

    public double getChest() {
        return chest;
    }

    public double getWaist() {
        return waist;
    }

    public double getHip() {
        return hip;
    }

    public double getSleeve() {
        return sleeve;
    }

    public double getLength() {
        return length;
    }

    @Override
    public String toString() {
        return "Chest:"+chest+" waist:"+waist+" Hip:"+hip+" Sleeve:"+sleeve+" Length:"+length; 
    }
  
    

    
   
}
