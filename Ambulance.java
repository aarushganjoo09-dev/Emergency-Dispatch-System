public class Ambulance extends GroundResponseUnit implements FuelPowered ,PatientCarrier {
    private double fuelCapacity;
    private double fuelEfficiency;
    private double level;
    private int patientCapacity;
    private int currentPatients;

    public Ambulance(String id, String name,
                     double maxSpeed, double trafficFactor) {

        super(id, name, maxSpeed, trafficFactor);

        fuelCapacity = 80.0;
        fuelEfficiency = 12.0;
        level=fuelCapacity;
        patientCapacity = 4;
    }
    @Override
    public String getCapability(){
        return "MEDICAL";
    }
    @Override
    public void refuel(double amount){
        level=fuelCapacity;
        level+=amount;
        if(level>=fuelCapacity){
            level=fuelCapacity;
        }
    }
    @Override
    public double getFuelLevel() {
        return level;
    }

    @Override
    public double getFuelCapacity() {
        return fuelCapacity;
    }
    @Override
    public double consumeFuel(double distance) {

        if (distance < 0) {
            throw new IllegalArgumentException(
                    "Distance cannot be negative"
            );
        }

        double Needed = distance / fuelEfficiency;

        if (Needed > level) {
            throw new IllegalStateException(
                    "Not enough fuel"
            );
        }

        level -= Needed;

        return Needed;
    }
    public boolean hasFuelFor(double distance){
        double Needed = distance / fuelEfficiency;

        return level >= Needed;
    }
    @Override
    public void boardPatients(int number){
        currentPatients += number;
    }

    @Override
    public void releasePatients(int number){
        currentPatients -= number;
    }
    @Override
    public int getPatientCapacity() {
        return patientCapacity;
    }

    @Override
    public int getCurrentPatients() {
        return currentPatients;
    }
    @Override
    public boolean hasResourcesFor(Incident incident) {

        if (!(incident instanceof MedicalIncident)) {
            return false;
        }

        MedicalIncident medical =
                (MedicalIncident) incident;

        double totalDistance =
                incident.getDistanceFromBase() * 2;

        double requiredFuel =
                totalDistance / fuelEfficiency;

        if (level < requiredFuel) {
            return false;
        }

        if (medical.getPatientCount() > patientCapacity) {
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

        score += 3 * currentPatients;

        if (level < fuelCapacity * policy.getLowFuelThreshold()) {
            score += policy.getLowFuelPenalty();
        }

        return score;
    }
}