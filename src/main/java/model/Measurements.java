package model;

import exception.InvalidOrderDataException;

public class Measurements {
    private double chest;
    private double waist;
    private double hip;
    private double sleeve;
    private double length;

    public Measurements(double chest, double waist, double hip, double sleeve, double length)
            throws InvalidOrderDataException {
        setChest(chest);
        setWaist(waist);
        setHip(hip);
        setSleeve(sleeve);
        setLength(length);
    }

    private boolean isValid(double value) {
        return value > 0;
    }

    public void setChest(double chest) throws InvalidOrderDataException {
        if (isValid(chest)) {
            this.chest = chest;
        } else {
            throw new InvalidOrderDataException("Invalid chest measurement");
        }
    }

    public void setWaist(double waist) throws InvalidOrderDataException {
        if (isValid(waist)) {
            this.waist = waist;
        } else {
            throw new InvalidOrderDataException("Invalid waist measurement");
        }
    }

    public void setHip(double hip) throws InvalidOrderDataException {
        if (isValid(hip)) {
            this.hip = hip;
        } else {
            throw new InvalidOrderDataException("Invalid hip measurement");
        }
    }

    public void setSleeve(double sleeve) throws InvalidOrderDataException {
        if (isValid(sleeve)) {
            this.sleeve = sleeve;
        } else {
            throw new InvalidOrderDataException("Invalid sleeve measurement");
        }
    }

    public void setLength(double length) throws InvalidOrderDataException {
        if (isValid(length)) {
            this.length = length;
        } else {
            throw new InvalidOrderDataException("Invalid length measurement");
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
        return "Chest:" + chest + " waist:" + waist + " Hip:" + hip + " Sleeve:" + sleeve + " Length:" + length;
    }
}