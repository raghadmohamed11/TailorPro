
package model;


public class Person {
   private String name;
   protected String phoneNum;
   private int id;
   
   public Person(String name,String phoneNum,int id){
       this.name=name;
       this.phoneNum=phoneNum;
       this.id=id;  
   }
   
   public String getName(){
       return name;
   }
   
   public void setName(String n){
       name=n;
   }
   
    public int getId(){
       return id;
   }
    public void setId(int i){
       id=i;
   }

    public String getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }
    
  
    public String getInfo(){
      return" Name:"+name+"  Phone number:"+phoneNum+"  ID:"+id;          
     }
}
