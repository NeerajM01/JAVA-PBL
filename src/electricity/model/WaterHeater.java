package electricity.model;

import electricity.exception.InvalidInputException;

public class WaterHeater extends Appliance {

    public WaterHeater(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
    }

    @Override
    public String getTypeName() { return "Water Heater"; }

    @Override
    public double getDutyCycle() { return 0.5; }
}
