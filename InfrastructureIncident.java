public class InfrastructureIncident extends Incident {

    private int affectedUsers;
    private boolean criticalService;


    public InfrastructureIncident(String id, String description,
                                  double distanceFromBase, int severity,
                                  int affectedUsers,
                                  boolean criticalService) {

        super(id, description, distanceFromBase, severity);


        this.affectedUsers = affectedUsers;
        this.criticalService = criticalService;
    }


    @Override
    public String getRequiredCapability() {
        return "REPAIR";
    }


    @Override
    public double getPriorityWeight() {

        double priority = 5 * getSeverity();

        if (criticalService) {
            priority += 10;
        }

        double userPart = affectedUsers / 100.0;

        if (userPart > 10) {
            userPart = 10;
        }

        priority += userPart;

        return priority;
    }


    @Override
    public double getWorkload() {

        return Math.ceil(
                getSeverity() + affectedUsers / 500.0
        );
    }


    public int getAffectedUsers() {
        return affectedUsers;
    }


    public boolean isCriticalService() {
        return criticalService;
    }
}