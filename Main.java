
import java.util.Scanner;

public class Main {
    private static String helper(Scanner scanner) {
        String inp = scanner.nextLine();
        while (inp.isEmpty()) {
            inp = scanner.nextLine();
        }
        return inp;
    }

    public static void main(String[] args) {
        System.out.println("Working Directory: "
                + System.getProperty("user.dir"));
        DispatchManager Person = new DispatchManager();
        Scanner scanner = new Scanner(System.in);

        Ambulance amb =
                new Ambulance("M1", "Ambulance 1", 100, 2.0);

        FireEngine FE =
                new FireEngine("h1", "Fire Engine 1", 89, 1.1);

        RepairVan RV =
                new RepairVan("R1", "Repair Van 1", 45);

        SearchDrone DR =
                new SearchDrone("k1", "Search Drone 1", 67);
        EvacuationBus bs = new EvacuationBus("D1", "Evacuation Bus 1", 77, 2.0);
        Person.addUnit(bs);

        Person.addUnit(amb);
        Person.addUnit(FE);
        Person.addUnit(RV);
        Person.addUnit(DR);
        Person.addUnit(bs);

        MedicalIncident MD =
                new MedicalIncident("K1", "Accident", 30, 4, 5, 2);

        FireIncident FR =
                new FireIncident("L1", "Fire inside building", 25, 3, 100, false);

        InfrastructureIncident Infra =
                new InfrastructureIncident("P1", "Power failure", 15, 1, 50, false);

        SearchIncident srch =
                new SearchIncident("G1", "Lost Person", 26, 3, 5, 100);

        Person.addIncident(MD);
        Person.addIncident(FR);
        Person.addIncident(Infra);
        Person.addIncident(srch);


        while (true) {

            System.out.println("\n===== EMERGENCY DISPATCH SYSTEM =====");
            System.out.println("1. Display Units");
            System.out.println("2. Display Incidents");
            System.out.println("3. Generate Report");
            System.out.println("4. Display Unserviceable Incidents");
            System.out.println("5. Save State");
            System.out.println("6. Exit");
            System.out.println("7. Load State");
            System.out.println("8. Dispatch Incident");
            System.out.println("9. Resolve Incident");
            System.out.println("10. Refuel All Units");
            System.out.println("11. Recharge All Drones");
            System.out.println("12. Refill All Water");
            System.out.println("13. Restock All Supplies");
            System.out.println("14. Remove Unit");
            System.out.println("15. Remove Incident");
            System.out.println("16. Display Dispatch Candidates");
            System.out.println("17. Add Response Unit");
            System.out.println("18. Report New Incident");
            System.out.println("19. Find Response Unit");
            System.out.println("20. Find Incident");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            switch (choice) {

                case 1:
                    Person.displayAllUnits();
                    break;

                case 2:
                    Person.displayAllIncidents();
                    break;

                case 3:
                    System.out.println(Person.generateReport());
                    break;

                case 4:
                    Person.displayUnserviceableIncidents();
                    break;

                case 5:
                    Person.saveState("emergency");
                    break;

                case 6:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                case 7:
                    Person.loadState("emergency");
                    break;
                case 8:

                    System.out.print(" Incident ID: ");
                    String incidentId = scanner.next();

                    try {

                        Person.dispatchBestUnit(incidentId);

                    } catch (IllegalArgumentException e) {

                        System.out.println("Error ");

                    }
                    break;
                case 9:

                    System.out.print("Incident ID: ");
                    String resolveId = scanner.next();

                    try {

                        Person.resolveIncident(resolveId);

                        System.out.println("resolved successfully.");

                    } catch (IllegalArgumentException e) {

                        System.out.println("Error");

                    }
                    break;
                case 10:
                    System.out.print("Enter fuel amount: ");
                    double fuelLevel = scanner.nextDouble();

                    Person.refuelAll(fuelLevel);
                    break;

                case 11:
                    System.out.print("Enter recharge amount: ");
                    double batteryLevel = scanner.nextDouble();

                    Person.rechargeAll(batteryLevel);
                    break;

                case 12:
                    System.out.print("Enter water amount: ");
                    double waterLevel = scanner.nextDouble();

                    Person.refillAllWater(waterLevel);
                    break;

                case 13:
                    System.out.println("Enter supply amount: ");
                    int supplyLevel = scanner.nextInt();

                    Person.restockAllSupplies(supplyLevel);
                    break;


            case 14:

                System.out.print("Enter Unit ID: ");
                String unitId = scanner.next();

                Person.removeUnit(unitId);

                System.out.println("Unit removed successfully.");
                break;

            case 15:

                System.out.print("Enter Incident ID: ");
                String removeIncidentId = scanner.next();

                Person.removeIncident(removeIncidentId);

                System.out.println("Incident removed successfully.");
                break;
                case 16:

                    System.out.print("Enter Incident ID: ");
                    String candidateId = scanner.next();

                    Person.displayDispatchCandidates(candidateId);

                    break;
                case 17:
                    try {
                        System.out.println("Select Unit Type: 1. Ambulance | 2. FireEngine | 3. RepairVan | 4. SearchDrone |5.EvacuationBus ");
                        int uType = Integer.parseInt(helper(scanner));

                        System.out.print("Enter Unit ID: ");
                        String Id = helper(scanner);

                        System.out.print("Enter Unit Name: ");
                        String Name = helper(scanner);

                        System.out.print("Enter Max Speed: ");
                        double Speed = Double.parseDouble(helper(scanner));

                        ResponseUnit newUnit;
                        if (uType == 1) {
                            System.out.print("Enter Traffic Factor");
                            double tf = Double.parseDouble(helper(scanner));
                            newUnit = new Ambulance(Id, Name, Speed, tf);
                        }
                        else if (uType == 3) {
                            newUnit = new RepairVan(Id, Name, Speed);
                        } else if (uType == 4) {
                            newUnit = new SearchDrone(Id, Name, Speed);
                        }else if (uType == 2) {
                            System.out.print("Enter Traffic Factor ");
                            double tf = Double.parseDouble(helper(scanner));
                            newUnit = new FireEngine(Id, Name, Speed, tf);
                        }  else {
                            System.out.println("Not valid");
                            break;
                        }

                        Person.addUnit(newUnit);
                        System.out.println("Unit " +Id + " added successfully.");
                    } catch (Exception e) {
                        System.out.println("Error adding unit");
                    }
                    break;

                case 18:
                    try {
                        System.out.println("Select Incident Type: 1. Medical | 2. Fire | 3. Infrastructure | 4. Search | 5. Evacuation");
                        int iType = Integer.parseInt(helper(scanner));

                        System.out.print(" Incident ID: ");
                        String Idi = helper(scanner);

                        System.out.print("Description: ");
                        String Desci = helper(scanner);

                        System.out.print(" Distance ");
                        double Disti = Double.parseDouble(helper(scanner));

                        System.out.print(" Severity (1-5): ");
                        int Sevi = Integer.parseInt(helper(scanner));

                        Incident newIncident;
                        if (iType == 1) {
                            System.out.print("Total Patients: ");
                            int pts = Integer.parseInt(helper(scanner));
                            System.out.print(" Critical Patients: ");
                            int crit = Integer.parseInt(helper(scanner));
                            newIncident = new MedicalIncident(Idi, Desci, Disti, Sevi, pts, crit);
                        }
                        else if (iType == 3) {
                            System.out.print("Affected Users: ");
                            int users = Integer.parseInt(helper(scanner));
                            System.out.print("Is Critical Service? ");
                            boolean crit = Boolean.parseBoolean(helper(scanner));
                            newIncident = new InfrastructureIncident(Idi, Desci, Disti, Sevi, users, crit);
                        }else if (iType == 2) {
                            System.out.print("Is this affected area ");
                            double area = Double.parseDouble(helper(scanner));
                            System.out.print("Hazardous material are present or not.");
                            boolean haz = Boolean.parseBoolean(helper(scanner));
                            newIncident = new FireIncident(Idi, Desci, Disti, Sevi, area, haz);
                        }
                        else if (iType == 5) {
                            System.out.print(" Number of people evacuated ");
                            int count = Integer.parseInt(helper(scanner));
                            System.out.print("High risk zone or not ");
                            boolean risk = Boolean.parseBoolean(helper(scanner));
                            newIncident = new EvacuationIncident(Idi, Desci, Disti, Sevi, count, risk);
                        }else if (iType == 4) {
                            System.out.print(" Missing Persons: ");
                            int missing = Integer.parseInt(helper(scanner));
                            System.out.print(" Search Zone");
                            double area = Double.parseDouble(helper(scanner));
                            newIncident = new SearchIncident(Idi, Desci, Disti, Sevi, missing, area);
                        }  else {
                            System.out.println("Not valid.");
                            break;
                        }

                        Person.addIncident(newIncident);
                        System.out.println("Incident " + Idi + " reported successfully.");
                    } catch (Exception e) {
                        System.out.println("Error " );
                    }
                    break;

                case 19:
                    System.out.print("Enter Unit ID to find: ");
                    String findUId = scanner.nextLine();

                    if (!findUId.isEmpty()) {
                    }else if(findUId.isEmpty()){
                        findUId = scanner.nextLine();
                    }

                    ResponseUnit foundUnit = Person.findUnit(findUId);
                    if (foundUnit == null) {
                        System.out.println("Unit not found: " + findUId);

                    } else {
                        foundUnit.displayInfo();
                    }
                    break;

                case 20:
                    System.out.print(" Incident ID to find: ");
                    String findIId = scanner.nextLine();
                    if (!findIId.isEmpty()) {

                    }else{
                        findIId = scanner.nextLine();
                    }

                    Incident foundIncident = Person.findIncident(findIId);
                    if (foundIncident == null) {
                        System.out.println("Incident does not exist " + findIId);
                    } else {
                        foundIncident.displayInfo();
                    }
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}