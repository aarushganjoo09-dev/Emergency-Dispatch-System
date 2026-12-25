public class RepairVan extends ResponseUnit implements FuelPowered, SupplyCarrier {
    private double fuelCapacity;
    private double fuelEfficiency;
    private int supplyCapacity;
    private double fuelLevel;
    private int supplyLevel;

    public RepairVan(String id, String name, double maxSpeed) {

        super(id, name, maxSpeed);
        fuelCapacity = 100;
        fuelEfficiency = 10;
        fuelLevel = fuelCapacity;

        supplyCapacity = 30;
        supplyLevel = supplyCapacity;
    }

    @Override
    public String getCapability() {
        return "REPAIR";
    }

    @Override
    public void refuel(double amount) {
        fuelLevel += amount;
        if (fuelLevel >= fuelCapacity) {
            fuelLevel = fuelCapacity;
        }
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double getFuelCapacity() {
        return fuelCapacity;
    }

    @Override
    public boolean hasFuelFor(double distance) {
        double fuelNeeded =
                distance / fuelEfficiency;

        return fuelLevel >= fuelNeeded;
    }

    @Override
    public double consumeFuel(double distance) {
        double min = distance / fuelEfficiency;

        if (fuelLevel < min) {
            throw new IllegalArgumentException("Not enough fuel");
        }
        fuelLevel = fuelLevel-min;
        return min;
    }

    @Override
    public void loadSupplies(int number) {

        if (number < 0) {
            throw new IllegalArgumentException(
                    "Supply amount cannot be negative"
            );
        }

        if (supplyLevel + number > supplyCapacity) {
            throw new IllegalStateException(
                    "Supply capacity exceeded"
            );
        }

        supplyLevel += number;
    }

    public void useSupplies(int number) {

        if (number < 0) {
            throw new IllegalArgumentException(
                    "Supply amount cannot be negative"
            );
        }

        if (number > supplyLevel) {
            throw new IllegalStateException(
                    "Not enough supplies"
            );
        }

        supplyLevel =supplyLevel-number;
    }

    @Override
    public int getSupplyLevel() {
        return supplyLevel;
    }

    @Override
    public int getSupplyCapacity() {
        return supplyCapacity;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {

        if (!(incident instanceof InfrastructureIncident)) {
            return false;
        }

        InfrastructureIncident infrastructure =
                (InfrastructureIncident) incident;

        double totalDistance =
                incident.getDistanceFromBase() * 2;

        if (!hasFuelFor(totalDistance)) {
            return false;
        }

        if (supplyLevel < infrastructure.getWorkload()) {
            return false;
        }

        return true;
    }
    @Override
    public double calculateDispatchScore(
            Incident incident,
            DispatchPolicy policy) {

        double score =
                super.calculateDispatchScore(incident, policy);

        if (fuelLevel <
                fuelCapacity * policy.getLowFuelThreshold()) {

            score += policy.getLowFuelPenalty();
        }

        if (supplyLevel <
                supplyCapacity * policy.getLowSupplyThreshold()) {

            score += policy.getLowSupplyPenalty();
        }

        return score;
    }
}