package electricity.model;

import electricity.exception.InvalidInputException;

public enum ConnectionType {

    DOMESTIC("Domestic", 7.00),
    COMMERCIAL("Commercial", 10.00);

    private final String label;
    private final double defaultRate;

    ConnectionType(String label, double defaultRate) {
        this.label = label;
        this.defaultRate = defaultRate;
    }

    public String getLabel() { return label; }
    public double getDefaultRate() { return defaultRate; }

    public static ConnectionType fromText(String text) throws InvalidInputException {
        try {
            return ConnectionType.valueOf(text);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidInputException("Please choose Domestic or Commercial.");
        }
    }
}
