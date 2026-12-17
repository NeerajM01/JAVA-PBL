package electricity.model;

/**
 * INTERFACE: anything that uses electricity must report daily and monthly units.
 * 1 unit = 1 kilowatt-hour (kWh).
 */
public interface EnergyConsumer {
    double getDailyUnits();
    double getMonthlyUnits(int days);
}
