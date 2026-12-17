package electricity.model;

import electricity.exception.InvalidInputException;

/**
 * ABSTRACTION: Appliance is an abstract class. We cannot write
 * "new Appliance(...)" because a plain "appliance" is too general.
 * It only holds what ALL appliances share, and forces every child class
 * to say its own type name and duty cycle (the abstract methods).
 *
 * INTERFACE: Appliance implements EnergyConsumer, so it must provide
 * getDailyUnits() and getMonthlyUnits().
 *
 * ENCAPSULATION: all fields are private. The outside world can only reach
 * them through getters and setters, and the setters CHECK the value first.
 * That way an Appliance object can never hold bad data.
 */
public abstract class Appliance implements EnergyConsumer {

    private String name;
    private double watts;
    private double hoursPerDay;
    private int quantity;

    public Appliance(String name, double watts, double hoursPerDay, int quantity)
            throws InvalidInputException {
        setName(name);
        setWatts(watts);
        setHoursPerDay(hoursPerDay);
        setQuantity(quantity);
    }

    public abstract String getTypeName();

    public abstract double getDutyCycle();

    @Override
    public double getDailyUnits() {
        return (watts * hoursPerDay * quantity * getDutyCycle()) / 1000.0;
    }

    @Override
    public double getMonthlyUnits(int days) {
        return getDailyUnits() * days;
    }

    public String getName() { return name; }
    public double getWatts() { return watts; }
    public double getHoursPerDay() { return hoursPerDay; }
    public int getQuantity() { return quantity; }

    public final void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Appliance name cannot be empty.");
        }
        if (name.trim().length() > 40) {
            throw new InvalidInputException("Appliance name must be 40 characters or fewer.");
        }
        this.name = name.trim();
    }

    public final void setWatts(double watts) throws InvalidInputException {
        if (!(watts > 0 && watts <= 10000)) {
            throw new InvalidInputException("Power must be more than 0 and at most 10000 watts.");
        }
        this.watts = watts;
    }

    public final void setHoursPerDay(double hoursPerDay) throws InvalidInputException {
        if (!(hoursPerDay >= 0 && hoursPerDay <= 24)) {
            throw new InvalidInputException("Hours per day must be between 0 and 24.");
        }
        this.hoursPerDay = hoursPerDay;
    }

    public final void setQuantity(int quantity) throws InvalidInputException {
        if (quantity < 1 || quantity > 100) {
            throw new InvalidInputException("Quantity must be between 1 and 100.");
        }
        this.quantity = quantity;
    }
}
