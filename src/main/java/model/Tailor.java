
package model;

public class Tailor extends Person{
    private String speciality;
    protected int activeOrdersCount;

    public Tailor(String name, String phoneNum, int id, String speciality,int activeOrdersCount) {
      super(name, phoneNum, id);
       this.speciality=speciality;
       if(activeOrdersCount<0)
       this.activeOrdersCount=0;
       else
         this.activeOrdersCount=activeOrdersCount;
      
    }

    public String getSpeciality() {
        return speciality;
    }

    public int getActiveOrdersCount() {
        return activeOrdersCount;
    }
    
    @Override
     public String getInfo(){
      return super.getInfo()+"  Speciality:"+speciality+"  Active Orders: "+activeOrdersCount;
     }
     
     public void assignOrder(){
         this.activeOrdersCount++;
     }
     public void completeOrder(){
         if(activeOrdersCount>0){
             this.activeOrdersCount--;
         }
     }
    
    
    
}
