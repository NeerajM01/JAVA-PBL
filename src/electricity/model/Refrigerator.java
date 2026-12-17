package electricity.model;

import electricity.exception.InvalidInputException;

public class Refrigerator extends Appliance {

    public Refrigerator(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        // A fridge is plugged in all day, so we ignore the hours given
        // and always pass 24 to the parent constructor.
        super(name, watts, 24, quantity);
    }

    @Override
    public String getTypeName() { return "Refrigerator"; }

    @Override
    public double getDutyCycle() { return 0.4; }
}
