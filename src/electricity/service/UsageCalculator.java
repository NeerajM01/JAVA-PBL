package electricity.service;

import electricity.exception.InvalidInputException;
import electricity.model.Appliance;
import electricity.model.ConnectionType;

import java.util.ArrayList;
import java.util.List;

public class UsageCalculator {

    private final List<Appliance> appliances = new ArrayList<>();
    private int days;
    private ConnectionType connectionType;
    private double ratePerUnit;
    private double totalUnits;
    private double totalCost;

    public void addAppliance(Appliance appliance) {
        appliances.add(appliance);
    }

    public void calculate(int days, ConnectionType connectionType, double ratePerUnit)
            throws InvalidInputException {
        if (appliances.isEmpty()) {
            throw new InvalidInputException("Please enter at least one appliance.");
        }
        if (days < 1 || days > 31) {
            throw new InvalidInputException("Days in month must be between 1 and 31.");
        }
        if (!(ratePerUnit >= 0 && ratePerUnit <= 1000)) {
            throw new InvalidInputException(connectionType.getLabel()
                    + " rate per unit must be between 0 and 1000.");
        }

        this.days = days;
        this.connectionType = connectionType;
        this.ratePerUnit = ratePerUnit;

        totalUnits = 0;
        for (Appliance a : appliances) {
            totalUnits += a.getMonthlyUnits(days);
        }
        totalCost = totalUnits * ratePerUnit;
    }

    public Appliance getHighestConsumer() {
        Appliance highest = null;
        for (Appliance a : appliances) {
            if (highest == null || a.getMonthlyUnits(days) > highest.getMonthlyUnits(days)) {
                highest = a;
            }
        }
        return highest;
    }

    public List<Appliance> getAppliances() { return appliances; }
    public int getDays() { return days; }
    public ConnectionType getConnectionType() { return connectionType; }
    public double getRatePerUnit() { return ratePerUnit; }
    public double getTotalUnits() { return totalUnits; }
    public double getTotalCost() { return totalCost; }
}
