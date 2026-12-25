public class FireIncident extends Incident {

    private double affectedArea;
    private boolean hazardousMaterial;


    public FireIncident(String id, String description,
                        double distanceFromBase, int severity,
                        double affectedArea,
                        boolean hazardousMaterial) {

        super(id, description, distanceFromBase, severity);


        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }


    @Override
    public String getRequiredCapability() {
        return "FIRE";
    }


    @Override
    public double getPriorityWeight() {

        double priority = 7 * getSeverity();

        if (hazardousMaterial) {
            priority += 15;
        }

        return priority;
    }


    @Override
    public double getWorkload() {
        return 300 * getSeverity()
                + 0.2 * affectedArea;
    }


    public double getAffectedArea() {
        return affectedArea;
    }


    public boolean hasHazardousMaterial() {
        return hazardousMaterial;
    }
}