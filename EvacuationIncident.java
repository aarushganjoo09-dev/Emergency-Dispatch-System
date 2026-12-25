
public class EvacuationIncident extends Incident {

    private int Count;
    private boolean RiskZone;

    public EvacuationIncident(
            String id,
            String description,
            double distanceFromBase,
            int severity,
            int evacueeCount,
            boolean highRiskZone) {

        super(id, description, distanceFromBase, severity);

        this.Count = evacueeCount;
        this.RiskZone = highRiskZone;
    }

    @Override
    public double getWorkload() {
        return Count;
    }

    @Override
    public String getRequiredCapability() {
        return "EVACUATION";
    }

    public int getEvacueeCount() {
        return Count;
    }

    public boolean DistanceZone() {
        return RiskZone;
    }

    @Override
    public double getPriorityWeight() {

        double priority = 6.0 * getSeverity();

        priority += Count / 5.0;

        if (RiskZone) {
            priority += 12.0;
        }

        return priority;
    }
}
