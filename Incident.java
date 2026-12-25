public class Incident{
    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id, String description,
                    double distanceFromBase, int severity) {

        if (id == null ) {
            throw new IllegalArgumentException(
                    "ID cannot be null"
            );
        }
        if (distanceFromBase < 0) {
            throw new IllegalArgumentException(
                    "Distance can't be negative"
            );
        }

        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException(
                    "Range of severity is between 1 to 5"
            );
        }

        this.id = id;
        this.description = description;
        this.distanceFromBase = distanceFromBase;
        this.severity = severity;

        status = "OPEN";
        assignedUnitId = null;
    }
    public String getRequiredCapability() {
        return "GENERAL";
    }


    public double getPriorityWeight() {
        return severity * 5;
    }
    public double getWorkload() {
        return severity;
    }
    public String getId() {
        return id;
    }
    public String getStatus(){
        return status;
    }

    public String getDescription() {
        return description;
    }
    public double getDistanceFromBase() {
        return distanceFromBase;
    }
    public String getAssignedUnitId() {
        return assignedUnitId;
    }
    public int getSeverity(){
        return severity;
    }
    public void restoreStatus(String status) {
        this.status = status;
    }
    public void assignUnit(String unitId) {
        assignedUnitId = unitId;
        status = "ASSIGNED";
    }
    public void resolve() {
        status = "RESOLVED";
    }
    public void displayInfo() {

        System.out.println("Incident ID: " + id);
        System.out.println("Description: " + description);
        System.out.println("Distance: " + distanceFromBase);
        System.out.println("Severity: " + severity);
        System.out.println("Status: " + status);
        System.out.println("Assigned Unit: " + assignedUnitId);
        System.out.println("Required Capability: "
                + getRequiredCapability());
        System.out.println("Priority Weight: "
                + getPriorityWeight());
        System.out.println("Workload: "
                + getWorkload());
    }
}