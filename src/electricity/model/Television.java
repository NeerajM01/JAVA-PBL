package electricity.model;

import electricity.exception.InvalidInputException;

public class Television extends Appliance {

    public Television(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
    }

    @Override
    public String getTypeName() { return "Television"; }

    @Override
    public double getDutyCycle() { return 1.0; }
}
