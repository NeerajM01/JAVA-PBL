package electricity.model;

import electricity.exception.InvalidInputException;

public class Fan extends Appliance {

    public Fan(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
    }

    @Override
    public String getTypeName() { return "Fan"; }

    @Override
    public double getDutyCycle() {
        return 0.8;
    }
}
