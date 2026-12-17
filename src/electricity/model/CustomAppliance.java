package electricity.model;

import electricity.exception.InvalidInputException;

public class CustomAppliance extends Appliance {

    private double dutyCycle;

    public CustomAppliance(String name, double watts, double hoursPerDay,
                           int quantity, double loadPercent) throws InvalidInputException {
        super(name, watts, hoursPerDay, quantity);
        setLoadPercent(loadPercent);
    }

    public final void setLoadPercent(double loadPercent) throws InvalidInputException {
        if (!(loadPercent > 0 && loadPercent <= 100)) {
            throw new InvalidInputException("Load factor must be more than 0 and at most 100 (%).");
        }
        this.dutyCycle = loadPercent / 100.0;
    }

    @Override
    public String getTypeName() { return "Custom"; }

    @Override
    public double getDutyCycle() { return dutyCycle; }
}
