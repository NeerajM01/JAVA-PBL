package electricity.model;

import electricity.exception.InvalidInputException;

public class Light extends Appliance {

    public Light(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
    }

    @Override
    public String getTypeName() { return "Light"; }

    @Override
    public double getDutyCycle() { return 1.0; }
}
