public class EvacuationBus extends GroundResponseUnit implements FuelPowered, PatientCarrier {
    private double Level;
    private double fuelCapacity = 120.0;
    private double fuelEfficiency = 6.0;
    private int patientCapacity = 30;
    private int currentPatients = 0;

    public EvacuationBus(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed, trafficFactor);
        this.Level = fuelCapacity;
    }

    @Override
    public String getCapability() {
        return "EVACUATION";
    }

    @Override
    public boolean canHandle(Incident incident) {
        return "EVACUATION".equalsIgnoreCase(incident.getRequiredCapability())
                || "GENERAL".equalsIgnoreCase(incident.getRequiredCapability());
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident instanceof EvacuationIncident) {
            EvacuationIncident evac = (EvacuationIncident) incident;
            boolean hasSpace = (patientCapacity - currentPatients) >= evac.getEvacueeCount();
            double requiredDistance = evac.getDistanceFromBase() * 2.0;
            return hasSpace && hasFuelFor(requiredDistance);
        }
        return true;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);

        if (policy != null && (Level / fuelCapacity) < policy.getLowFuelThreshold()) {
            score += policy.getLowFuelPenalty();
        }
        return score;
    }

    @Override
    public void refuel(double amount) {
        if (amount <= 0) return;
        if(this.fuelCapacity<this.Level+amount){
            this.Level=this.fuelCapacity;
        }
        else {
            this.Level = this.Level + amount;
        }
    }

    @Override
    public double getFuelLevel() { return Level; }

    @Override
    public double getFuelCapacity() { return fuelCapacity; }

    @Override
    public double consumeFuel(double distance) {
        double requiredFuel = distance / fuelEfficiency;
        if(this.Level-requiredFuel<0){
            this.Level=0;
        }
        else{
            this.Level=this.Level-requiredFuel;
        }
        return requiredFuel;
    }

    @Override
    public boolean hasFuelFor(double distance) {
        return (distance / fuelEfficiency) <= Level;
    }
    @Override
    public void boardPatients(int number) {
        if (number < 0 || currentPatients + number > patientCapacity) return;
        this.currentPatients += number;
    }

    @Override
    public void releasePatients(int number) {
        if (number < 0) return;
        if(this.currentPatients-number<0){
            this.currentPatients=0;
        }
        else{
            this.currentPatients=this.currentPatients-number;
        }
    }

    @Override
    public int getPatientCapacity() { return patientCapacity; }

    @Override
    public int getCurrentPatients() { return currentPatients; }

    @Override
    public void move(double distance) {
        if (distance < 0) return;
        consumeFuel(distance);
        super.move(distance);
    }
}