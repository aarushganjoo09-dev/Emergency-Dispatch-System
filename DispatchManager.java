import java.io.FileWriter;
import java.io.*;
import java.util.*;
public class DispatchManager {
    private ResponseUnit[] units;
    private Incident[] incidents;
    private int unitCount;
    private int incidentCount;
    private DispatchPolicy policy;

    public DispatchManager() {
        units = new ResponseUnit[50];
        incidents = new Incident[100];
        unitCount = 0;
        incidentCount = 0;

        policy = new DispatchPolicy();
    }

    synchronized void addUnit(ResponseUnit unit) {
        units[unitCount] = unit;
        unitCount++;
    }
    public synchronized ArrayList<Incident> getIncidentsSortedByPriority() {

        ArrayList<Incident> list = new ArrayList<>();

        for (int i = 0; i < incidentCount; i++) {
            list.add(incidents[i]);
        }

        list.sort(
                Comparator.comparingDouble(Incident::getPriorityWeight)
                        .reversed()
                        .thenComparingDouble(Incident::getDistanceFromBase)
                        .thenComparing(Incident::getId)
        );

        return list;
    }
    public synchronized void addIncident(Incident incident) {
        incidents[incidentCount] = incident;
        incidentCount++;
    }
    public synchronized ArrayList<ResponseUnit> getAvailableUnits() {

        ArrayList<ResponseUnit> available = new ArrayList<>();

        for (int i = 0; i < unitCount; i++) {
            if (units[i].isAvailable()) {
                available.add(units[i]);
            }
        }

        return available;
    }
    public synchronized ArrayList<ResponseUnit> getUnitsSortedByDistance() {

        ArrayList<ResponseUnit> list = new ArrayList<>();

        for (int i = 0; i < unitCount; i++) {
            list.add(units[i]);
        }

        list.sort(
                Comparator.comparingDouble(
                        ResponseUnit::getTotalDistanceTravelled
                )
        );

        return list;
    }
    public synchronized ArrayList<Incident> getIncidentsByStatus(String status) {

        ArrayList<Incident> filtered = new ArrayList<>();

        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getStatus().equalsIgnoreCase(status)) {
                filtered.add(incidents[i]);
            }
        }

        return filtered;
    }
    public synchronized String getIncidentStatus(String id) {
        Incident incident = findIncident(id);
        if (incident == null) {
            return null;
        }
        return incident.getStatus();
    }

    public synchronized ResponseUnit findUnit(String id) {

        for (int i = 0; i < unitCount; i++) {
            if (!units[i].getId().equals(id)) {
            }
            else if(units[i].getId().equals(id)){
                return units[i];
            }
        }
        return null;
    }

    public synchronized Incident findIncident(String id) {

        for (int i = 0; i < incidentCount; i++) {

            if (!incidents[i].getId().equals(id)) {

            }
            else if(incidents[i].getId().equals(id)){
                return incidents[i];
            }
        }

        return null;
    }

    synchronized void removeUnit(String id) {
        int count = 0;
        for (int i = 0; i < unitCount; i++) {
            if (!units[i].getId().equals(id)) {

            }
            else if(units[i].getId().equals(id)){
                count = i;
                break;
            }
        }
        for (int i = count; i < unitCount - 1; i++) {
            units[i] = units[i + 1];
        }
        units[unitCount - 1] = null;
        unitCount--;
    }

    synchronized void removeIncident(String id) {
        int place = 0;
        for (int i = 0; i < incidentCount; i++) {
            if (!incidents[i].getId().equals(id)) {

            }
            else if(incidents[i].getId().equals(id)){
                place = i;
                break;
            }
        }
        for (int i = place; i < incidentCount; i++) {
            incidents[i] = incidents[i + 1];
        }
        incidents[incidentCount - 1] = null;
        incidentCount--;
    }

    public synchronized ResponseUnit dispatchBestUnit(String incidentId) {
        Incident curr = findIncident(incidentId);
        if (curr == null) {
            throw new IllegalArgumentException(
                    "Incident does not exist"
            );
        }
        if (!curr.getStatus().equals("OPEN")) {
            throw new IllegalArgumentException("Incident is not open");
        }
        ResponseUnit bestUnit = null;
        double max = Double.MAX_VALUE;
        for (int i = 0; i < unitCount; i++) {
            ResponseUnit unit = units[i];
            if (!unit.isAvailable()) {
                continue;
            }
            if (!unit.canHandle(curr)) {
                continue;
            }

            if (!unit.hasResourcesFor(curr)) {
                continue;
            }
            double score = unit.calculateDispatchScore(curr, policy);
            if (bestUnit == null || score < max) {

                bestUnit = unit;
                max = score;
            } else if (score == max &&
                    unit.getId().compareTo(
                            bestUnit.getId()
                    ) < 0) {

                bestUnit = unit;
            }
        }
            if (bestUnit== null) {
                throw new IllegalArgumentException(
                        "NoSuitableUnitException"
                );
            }
        bestUnit.assignIncident(
                curr.getId()
        );
        curr.assignUnit(
                bestUnit.getId()
        );

        bestUnit.move(
                curr.getDistanceFromBase()
        );

        System.out.println(
                "Unit " + bestUnit.getId() +
                        " dispatched to incident " +
                        curr.getId()
        );
        return bestUnit;
        }

    public synchronized void displayDispatchCandidates(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident not found"
            );
        }

        System.out.println(
                "Incident: " + incident.getId()
        );

        System.out.println(
                "Description: " + incident.getDescription()
        );

        System.out.println(
                "Severity: " + incident.getSeverity()
        );

        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for (int i = 0; i < unitCount; i++) {

            ResponseUnit unit = units[i];

            if (!unit.isAvailable()) {

                System.out.println(
                        unit.getId() +
                                " REJECTED Currently assigned"
                );

                continue;
            }
            if (!unit.canHandle(incident)) {

                System.out.println(
                        unit.getId() +
                                " REJECTED Capability mismatch"
                );

                continue;
            }

            if (!unit.hasResourcesFor(incident)) {

                System.out.println(
                        unit.getId() +
                                " REJECTED Insufficient resources"
                );

                continue;
            }
            double score =
                    unit.calculateDispatchScore(
                            incident,
                            policy
                    );

            System.out.println(
                    unit.getId() +
                            " ELIGIBLE Score = " +
                            score
            );

            if (bestUnit == null ||
                    score < bestScore) {

                bestUnit = unit;
                bestScore = score;

            } else if (score == bestScore &&
                    unit.getId().compareTo(
                            bestUnit.getId()
                    ) < 0) {

                bestUnit = unit;
            }
        }

        if (bestUnit != null) {

            System.out.println(
                    "Best candidate: " +
                            bestUnit.getId()
            );

        } else {

            System.out.println(
                    "No suitable unit available."
            );
        }
    }

    public synchronized void resolveIncident(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident not found"
            );
        }

        if (!incident.getStatus().equals("ASSIGNED")) {
            throw new IllegalArgumentException(
                    "Incident must be assigned before resolving"
            );
        }

        String unitId = incident.getAssignedUnitId();

        ResponseUnit unit = findUnit(unitId);

        if (unit == null) {
            throw new IllegalStateException(
                    "Assigned unit not found"
            );
        }


        if (!(unit instanceof PatientCarrier &&
                incident instanceof MedicalIncident)) {

        }
            else if(unit instanceof PatientCarrier &&
                    incident instanceof MedicalIncident){
                MedicalIncident medical =
                        (MedicalIncident) incident;

                PatientCarrier ambulance =
                        (PatientCarrier) unit;

                ambulance.boardPatients(
                        medical.getPatientCount()
                );

                ambulance.releasePatients(
                        medical.getPatientCount()
                );
        }

        if (!(unit instanceof WaterCarrier &&
                incident instanceof FireIncident)) {


        }else if((unit instanceof WaterCarrier &&
                    incident instanceof FireIncident)){
                WaterCarrier fireEngine =
                        (WaterCarrier) unit;

                fireEngine.useWater(
                        incident.getWorkload());
        }

        if (!(unit instanceof SupplyCarrier &&
                incident instanceof InfrastructureIncident)) {

            }
         else if(unit instanceof SupplyCarrier &&
                incident instanceof InfrastructureIncident){
            SupplyCarrier repairVan =
                    (SupplyCarrier) unit;

            repairVan.useSupplies(
                    (int) incident.getWorkload()
            );
        }

        if (!(unit instanceof BatteryPowered &&
                incident instanceof SearchIncident)) {

                    }
        else if(unit instanceof BatteryPowered &&
                incident instanceof SearchIncident){
            BatteryPowered drone =
                    (BatteryPowered) unit;

            double searchBattery =
                    incident.getWorkload();

            drone.consumeBattery(
                    searchBattery
            );
        }

        unit.move(
                incident.getDistanceFromBase()
        );

        incident.resolve();
        unit.releaseIncident();
        unit.incrementCompletedIncidents();

        System.out.println(
                "Incident " + incidentId +
                        " resolved by unit " + unitId
        );
    }

    public synchronized void refuelAll(double amount) {

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "Fuel amount cannot be negative"
            );
        }

        for (int i = 0; i < unitCount; i++) {

            if (units[i] instanceof FuelPowered) {

                FuelPowered unit =
                        (FuelPowered) units[i];

                unit.refuel(amount);
            }
        }

        System.out.println("All  units are refuelled.");
    }

    public synchronized void rechargeAll(double amount) {

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "Recharge amount cannot be negative"
            );
        }

        for (int i = 0; i < unitCount; i++) {

            if (units[i] instanceof BatteryPowered) {

                BatteryPowered unit =
                        (BatteryPowered) units[i];

                unit.recharge(amount);
            }
        }

        System.out.println("All  units are recharged.");
    }


    public synchronized void refillAllWater(double amount) {

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "Water amount cannot be negative"
            );
        }

        for (int i = 0; i < unitCount; i++) {

            if (units[i] instanceof WaterCarrier) {

                WaterCarrier unit =
                        (WaterCarrier) units[i];

                unit.refillWater(amount);
            }
        }

        System.out.println("All water carriers are refilled.");
    }


    public synchronized void restockAllSupplies(int amount) {

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "Supply amount cannot be negative"
            );
        }

        for (int i = 0; i < unitCount; i++) {

            if (units[i] instanceof SupplyCarrier) {

                SupplyCarrier unit =
                        (SupplyCarrier) units[i];

                unit.loadSupplies(amount);
            }
        }
        System.out.println("All supply carriers are restocked.");
    }

        public void displayAllUnits() {

            for (int i = 0; i < unitCount; i++) {

                units[i].displayInfo();

                System.out.println();
            }
    }
    public void displayAllIncidents() {

        boolean foundActive = false;

        for (int i = 0; i < incidentCount; i++) {
            if ("RESOLVED".equalsIgnoreCase(incidents[i].getStatus())) {
                continue;
            }
            incidents[i].displayInfo();
            System.out.println();
            foundActive = true;
        }

        if (!foundActive) {
            System.out.println("No active incidents.");
        }
    }
    public synchronized String generateReport() {

        int availableUnits = 0;
        int busyUnits = 0;
        double totalDistance = 0;
        int totalCompleted = 0;

        int openIncidents = 0;
        int assignedIncidents = 0;
        int resolvedIncidents = 0;
        int unresolvedSevere = 0;

        ResponseUnit mostCompletedUnit = null;
        Incident highestPriorityIncident = null;

        for (int i = 0; i < unitCount; i++) {

            ResponseUnit unit = units[i];

            if (unit.isAvailable()) {
                availableUnits++;
            } else {
                busyUnits++;
            }

            totalDistance += unit.getTotalDistanceTravelled();
            totalCompleted += unit.getCompletedIncidents();

            if (mostCompletedUnit == null ||
                    unit.getCompletedIncidents() >
                            mostCompletedUnit.getCompletedIncidents()) {

                mostCompletedUnit = unit;
            }
        }

        for (int i = 0; i < incidentCount; i++) {

            Incident incident = incidents[i];

            if (incident.getStatus().equals("OPEN")) {
                openIncidents++;

                if (highestPriorityIncident == null ||
                        incident.getPriorityWeight() >
                                highestPriorityIncident.getPriorityWeight()) {

                    highestPriorityIncident = incident;
                }

            } else if (incident.getStatus().equals("ASSIGNED")) {
                assignedIncidents++;

            } else if (incident.getStatus().equals("RESOLVED")) {
                resolvedIncidents++;
            }

            if (!incident.getStatus().equals("RESOLVED") &&
                    incident.getSeverity() >= 4) {

                unresolvedSevere++;
            }
        }

        String report = "";

        report += "\nDISPATCH REPORT\n";
        report += "Total response units: " + unitCount + "\n";
        report += "Available units: " + availableUnits + "\n";
        report += "Busy units: " + busyUnits + "\n";
        report += "Total distance travelled: " + totalDistance + " km\n";
        report += "Total incidents completed: " + totalCompleted + "\n";
        report += "OPEN incidents: " + openIncidents + "\n";
        report += "ASSIGNED incidents: " + assignedIncidents + "\n";
        report += "RESOLVED incidents: " + resolvedIncidents + "\n";
        report += "Unresolved severe incidents: " + unresolvedSevere + "\n";

        if (mostCompletedUnit != null) {
            report += "Most completed unit: "
                    + mostCompletedUnit.getId() + "\n";
        }

        if (highestPriorityIncident != null) {
            report += "Highest priority OPEN incident: "
                    + highestPriorityIncident.getId() + "\n";
        }

        return report;
    }
    public void displayUnserviceableIncidents() {

        System.out.println("\n UNSERVICABALE INCIDENTS");

        boolean found = false;

        for (int i = 0; i < incidentCount; i++) {

            Incident incident = incidents[i];

            if (!incident.getStatus().equals("OPEN")) {
                continue;
            }

            boolean serviceable = false;

            for (int j = 0; j < unitCount; j++) {

                ResponseUnit unit = units[j];

                if (unit.isAvailable() &&
                        unit.canHandle(incident) &&
                        unit.hasResourcesFor(incident)) {

                    serviceable = true;
                    break;
                }
            }

            if (!serviceable) {

                System.out.println(
                        incident.getId() + " - " +
                                incident.getRequiredCapability() +
                                " - No suitable unit"
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("All OPEN incidents are serviceable.");
        }
    }
    public synchronized void saveState(String prefix) {

        try {
            FileWriter unitFile =
                    new FileWriter(prefix + "_units.csv");

            for (int i = 0; i < unitCount; i++) {

                ResponseUnit unit = units[i];

                unitFile.write(
                        unit.getClass().getSimpleName() + "," +
                                unit.getId() + "," +
                                unit.getName() + "," +
                                unit.getMaxSpeed() + "," +
                                unit.getTotalDistanceTravelled() + "," +
                                unit.isAvailable() + "," +
                                unit.getCompletedIncidents() + "\n"
                );
            }

            unitFile.close();

            FileWriter incidentFile =
                    new FileWriter(prefix + "_incidents.csv");

            for (int i = 0; i < incidentCount; i++) {

                Incident incident = incidents[i];
                if (incident instanceof MedicalIncident) {

                    MedicalIncident medical =
                            (MedicalIncident) incident;

                    incidentFile.write(
                            "MedicalIncident," +
                                    medical.getId() + "," +
                                    medical.getDescription() + "," +
                                    medical.getDistanceFromBase() + "," +
                                    medical.getSeverity() + "," +
                                    medical.getStatus() + "," +
                                    medical.getPatientCount() + "," +
                                    medical.getCriticalPatients() + "\n"
                    );
                }
            else if (incident instanceof FireIncident) {
                    FireIncident fire = (FireIncident) incident;
                    incidentFile.write(
                            "FireIncident," +
                                    fire.getId() + "," +
                                    fire.getDescription() + "," +
                                    fire.getDistanceFromBase() + "," +
                                    fire.getSeverity() + "," +
                                    fire.getStatus() + "\n"
                    );
                }
                else if (incident instanceof InfrastructureIncident) {
                    InfrastructureIncident infra = (InfrastructureIncident) incident;
                    incidentFile.write(
                            "InfrastructureIncident," +
                                    infra.getId() + "," +
                                    infra.getDescription() + "," +
                                    infra.getDistanceFromBase() + "," +
                                    infra.getSeverity() + "," +
                                    infra.getStatus() + "\n"
                    );
                }
                else if (incident instanceof SearchIncident) {
                    SearchIncident search = (SearchIncident) incident;
                    incidentFile.write(
                            "SearchIncident," +
                                    search.getId() + "," +
                                    search.getDescription() + "," +
                                    search.getDistanceFromBase() + "," +
                                    search.getSeverity() + "," +
                                    search.getStatus() + "\n"
                    );
                }
                else if (incident instanceof EvacuationIncident) {
                    EvacuationIncident evac = (EvacuationIncident) incident;
                    incidentFile.write(
                            "EvacuationIncident," +
                                    evac.getId() + "," +
                                    evac.getDescription() + "," +
                                    evac.getDistanceFromBase() + "," +
                                    evac.getSeverity() + "," +
                                    evac.getStatus() + "," +
                                    evac.getEvacueeCount() + "," +
                                    evac.DistanceZone() + "\n"
                    );
                }
                else {
                    incidentFile.write(
                            "Incident," +
                                    incident.getId() + "," +
                                    incident.getDescription() + "," +
                                    incident.getDistanceFromBase() + "," +
                                    incident.getSeverity() + "," +
                                    incident.getStatus() + "\n"
                    );
                }
            }

            incidentFile.close();

            System.out.println("State saved successfully.");

        } catch (IOException e) {

            System.out.println("Error saving state");
        }
    }

    public void loadState(String prefix) {

        File unitPath = new File("AP assignment/src/" + prefix + "_units.csv");

        File incidentPath = new File("AP assignment/src/" + prefix + "_incidents.csv");

// Check alternative locations
        if (!unitPath.exists()) {
            unitPath = new File("src/" + prefix + "_units.csv");
        }

        if (!unitPath.exists()) {
            unitPath = new File(prefix + "_units.csv");
        }

        if (!incidentPath.exists()) {
            incidentPath = new File("src/" + prefix + "_incidents.csv");
        }

        if (!incidentPath.exists()) {
            incidentPath = new File(prefix + "_incidents.csv");
        }

        // Check whether both files exist
        if (!unitPath.exists() || !incidentPath.exists()) {
            System.out.println("CSV files not found!");
            System.out.println("Units file: " + unitPath.getAbsolutePath());
            System.out.println("Incidents file: " + incidentPath.getAbsolutePath());
            return;
        }

        // Reset current system data
        units = new ResponseUnit[50];
        unitCount = 0;

        incidents = new Incident[100];
        incidentCount = 0;

        try (
                BufferedReader unitFile =
                        new BufferedReader(new FileReader(unitPath));

                BufferedReader incidentFile =
                        new BufferedReader(new FileReader(incidentPath))
        ) {

            String line;

            // ==================================
            // LOAD RESPONSE UNITS
            // ==================================

            while ((line = unitFile.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length < 7) {
                    System.out.println("Invalid unit row: " + line);
                    continue;
                }

                String type = data[0].trim();
                String id = data[1].trim();
                String name = data[2].trim();

                double maxSpeed =
                        Double.parseDouble(data[3].trim());

                double totalDistance =
                        Double.parseDouble(data[4].trim());

                boolean available =
                        Boolean.parseBoolean(data[5].trim());

                int completedIncidents =
                        Integer.parseInt(data[6].trim());

                ResponseUnit unit;

                if (type.equals("Ambulance")) {

                    unit = new Ambulance(
                            id, name, maxSpeed, 1.2
                    );

                } else if (type.equals("FireEngine")) {

                    unit = new FireEngine(
                            id, name, maxSpeed, 1.1
                    );

                } else if (type.equals("RepairVan")) {

                    unit = new RepairVan(
                            id, name, maxSpeed
                    );

                } else if (type.equals("SearchDrone")) {

                    unit = new SearchDrone(
                            id, name, maxSpeed
                    );

                } else {

                    unit = new ResponseUnit(
                            id, name, maxSpeed
                    );
                }

                unit.restoreState(
                        totalDistance,
                        available,
                        completedIncidents
                );

                addUnit(unit);
            }

            // ==================================
            // LOAD INCIDENTS
            // ==================================

            while ((line = incidentFile.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length < 6) {
                    System.out.println("Invalid incident row: " + line);
                    continue;
                }

                String type = data[0].trim();
                String id = data[1].trim();
                String description = data[2].trim();

                double distance =
                        Double.parseDouble(data[3].trim());

                int severity =
                        Integer.parseInt(data[4].trim());

                Incident incident;

                if (type.equals("MedicalIncident")) {

                    incident = new MedicalIncident(
                            id, description, distance,
                            severity, 2, 1
                    );

                } else if (type.equals("FireIncident")) {

                    incident = new FireIncident(
                            id, description, distance,
                            severity, 1000, false
                    );

                } else if (type.equals("InfrastructureIncident")) {

                    incident = new InfrastructureIncident(
                            id, description, distance,
                            severity, 500, false
                    );

                } else if (type.equals("SearchIncident")) {

                    incident = new SearchIncident(
                            id, description, distance,
                            severity, 2, 10
                    );

                } else if (type.equals("EvacuationIncident")) {

                    int count = 10;

                    if (data.length > 6 && !data[6].trim().isEmpty()) {
                        count = Integer.parseInt(data[6].trim());
                    }

                    boolean riskZone = false;

                    if (data.length > 7 && !data[7].trim().isEmpty()) {
                        riskZone = Boolean.parseBoolean(data[7].trim());
                    }

                    incident = new EvacuationIncident(
                            id, description, distance,
                            severity, count, riskZone
                    );

                } else {

                    incident = new Incident(
                            id, description, distance, severity
                    );
                }

                // Restore incident status
                incident.restoreStatus(data[5].trim());

                addIncident(incident);
            }

            System.out.println("Units loaded successfully.");
            System.out.println("Incidents loaded successfully.");

        } catch (Exception e) {

            System.out.println("Error loading state!");
            e.printStackTrace();
        }
    }

}

