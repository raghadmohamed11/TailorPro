
package model;

public class Customer extends Person {
    private Measurements measurements;

    public Customer(Measurements measurements, String name, String phoneNum, int id) {
        super(name, phoneNum, id);
        this.measurements = measurements;
    }
    
    public void updateMeasurements(Measurements newMeasurements){
        if(newMeasurements!=null)
       this.measurements =newMeasurements;
    }
    
    @Override
    public String getInfo(){
        return super.getInfo()+" | Measurements: "+measurements;
    }
    
}
