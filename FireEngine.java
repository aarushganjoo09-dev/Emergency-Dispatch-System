public class FireEngine extends GroundResponseUnit
        implements FuelPowered, WaterCarrier {

    private double fuelLevel;
    private double fuelCapacity;
    private double fuelEfficiency;

    private double waterLevel;
    private double waterCapacity;

    public FireEngine(String id, String name,
                      double maxSpeed, double trafficFactor) {

        super(id, name, maxSpeed, trafficFactor);

        fuelCapacity = 150.0;
        fuelLevel = 150.0;
        fuelEfficiency = 5.0;

        waterCapacity = 3000.0;
        waterLevel = 3000.0;
    }
    @Override
    public String getCapability() {
        return "FIRE";
    }

    @Override
    public void refuel(double amount) {
        fuelLevel += amount;

        if (fuelLevel > fuelCapacity) {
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
    public double consumeFuel(double distance) {

        double fuelNeeded = distance / fuelEfficiency;

        fuelLevel -= fuelNeeded;

        return fuelNeeded;
    }

    @Override
    public boolean hasFuelFor(double distance) {

        if (distance < 0) {
            return false;
        }

        double fuelNeeded = distance / fuelEfficiency;

        return fuelLevel >= fuelNeeded;
    }
    @Override
    public void refillWater(double amount) {

        waterLevel += amount;

        if (waterLevel > waterCapacity) {
            waterLevel = waterCapacity;
        }
    }

    @Override
    public void useWater(double amount) {
        waterLevel -= amount;
    }

    @Override
    public double getWaterLevel() {
        return waterLevel;
    }

    @Override
    public double getWaterCapacity() {
        return waterCapacity;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {


            if (!(incident instanceof FireIncident)) {
                return false;
            }

            FireIncident fire =
                    (FireIncident) incident;

            // Fuel required for round trip
            double totalDistance =
                    incident.getDistanceFromBase() * 2;

            double fuelNeeded =
                    totalDistance / fuelEfficiency;


            double waterNeeded =
                    fire.getWorkload();

            if (fuelLevel < fuelNeeded) {
                return false;
            }

            if (waterLevel < waterNeeded) {
                return false;
            }

            return true;
        }


    @Override
    public void move(double distance) {

        consumeFuel(distance);

        super.move(distance);
    }
    @Override
    public double calculateDispatchScore(
            Incident incident, DispatchPolicy policy) {

        double score = super.calculateDispatchScore(incident, policy);

        if (fuelLevel < fuelCapacity * policy.getLowFuelThreshold()) {
            score += policy.getLowFuelPenalty();
        }

        if (waterLevel < waterCapacity * policy.getLowWaterThreshold()) {
            score += policy.getLowWaterPenalty();
        }

        return score;
    }

}