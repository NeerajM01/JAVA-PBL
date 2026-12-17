package electricity.model;

import electricity.exception.InvalidInputException;

public class AirConditioner extends Appliance {

    public AirConditioner(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
    }

    @Override
    public String getTypeName() {
        return "Air Conditioner";
    }

    @Override
    public double getDutyCycle() {
        return 0.6; // the compressor switches on and off to hold the set temperature
    }
}
