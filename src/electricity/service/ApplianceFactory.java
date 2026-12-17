package electricity.service;

import electricity.exception.InvalidInputException;
import electricity.model.AirConditioner;
import electricity.model.Appliance;
import electricity.model.CustomAppliance;
import electricity.model.Fan;
import electricity.model.Light;
import electricity.model.Refrigerator;
import electricity.model.Television;
import electricity.model.WaterHeater;

public class ApplianceFactory {

    public static final String CUSTOM = "Custom";

    public static final String[] TYPES = {
        "Light", "Fan", "Television", "Air Conditioner", "Refrigerator", "Water Heater", CUSTOM
    };

    public static Appliance createAppliance(String type, String name, double watts,
                                            double hoursPerDay, int quantity,
                                            double loadPercent)
            throws InvalidInputException {
        switch (type) {
            case "Light": return new Light(name, watts, hoursPerDay, quantity);
            case "Fan": return new Fan(name, watts, hoursPerDay, quantity);
            case "Television": return new Television(name, watts, hoursPerDay, quantity);
            case "Air Conditioner": return new AirConditioner(name, watts, hoursPerDay, quantity);
            case "Refrigerator": return new Refrigerator(name, watts, hoursPerDay, quantity);
            case "Water Heater": return new WaterHeater(name, watts, hoursPerDay, quantity);
            case CUSTOM: return new CustomAppliance(name, watts, hoursPerDay, quantity, loadPercent);
            default: throw new InvalidInputException("Unknown appliance type: " + type);
        }
    }
}
