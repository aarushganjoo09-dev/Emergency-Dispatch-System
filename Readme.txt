ASSIGNMENT 4 - CONCURRENT EMERGENCY RESPONSE CONTROL CENTRE

1. STUDENT
Aarush Ganjoo
2025016

2. COMPILATION (from the src folder)
javac *.java

3. EXECUTION
java EmergencyResponseGUI

4. PACKAGE / WORKING DIRECTORY
No packages are used (default package). Run both commands from the src
folder. Save/Load CSV files are read/written in the working directory.

5. RUNNABLE CLASS
IncidentResponseTask implements Runnable. It holds the DispatchManager,
the incident id, the delay in milliseconds and a ResponseListener.
ResponseListener is a small callback interface that keeps the task free of
any Swing code.

6. WHAT run() DOES
a) Calls listener.onStarted(id) (GUI shows "started" / "is being handled").
b) Thread.sleep(delay) to simulate handling.
c) Calls the existing manager.resolveIncident(id). The logic is not copied.
d) Calls listener.onResolved(id) so the GUI refreshes.
If resolveIncident throws a RuntimeException, listener.onFailed is called.

7. HOW A SIMULATION IS STARTED
The "Start Response" button (System Operations panel) calls startResponse()
in EmergencyResponseGUI. It reads the incident id, validates it, creates an
IncidentResponseTask, wraps it in new Thread(task, "response-<id>") and calls
thread.start(). run() is never called directly, and no sleeping happens in
the button listener, so the event-dispatch thread stays free.

8. SIMULATED DELAY RULE
delay = 2000 ms + 500 ms * incident severity (2.5 s for severity 1 up to
4.5 s for severity 5).

9. SYNCHRONIZATION
DispatchManager methods that read or change the shared unit/incident arrays
and the state inside them are synchronized on the manager: addUnit,
addIncident, removeUnit, removeIncident, dispatchBestUnit, resolveIncident,
refuelAll, rechargeAll, refillAllWater, restockAllSupplies, loadState,
saveState, findUnit, findIncident, getIncidentStatus, getAvailableUnits,
getUnitsSortedByDistance, getIncidentsSortedByPriority, getIncidentsByStatus,
generateReport and displayDispatchCandidates.
Reason: resolveIncident changes several related things together (incident
ASSIGNED -> RESOLVED, unit made available, assigned incident cleared,
completed count incremented, unit resources consumed). Another thread
(dispatch on the Swing thread, or another response thread) must never see
a half-finished update, and two threads must not modify the arrays or the
same unit at once. The readers use the same lock so that reports and the
status panel always see a consistent snapshot. The console-only display
methods used by Main (single threaded) are not synchronized.

10. PREVENTING DUPLICATE SIMULATIONS
EmergencyResponseGUI keeps a Map<String, Thread> activeResponses (incident id
-> running thread), accessed only on the Swing event-dispatch thread. A
second Start Response for an id already in the map is rejected with a
message. The entry is removed (on the event-dispatch thread) when the task
reports resolved, interrupted or failed. Manual "Resolve Incident" is also
rejected for an incident whose simulation is running. In addition,
resolveIncident itself only accepts ASSIGNED incidents.

11. GUI REFRESH FROM THE BACKGROUND THREAD
The GUI implements ResponseListener (SwingResponseListener). Every callback
wraps its work in SwingUtilities.invokeLater(...), so appending to the
output area, updating the "Active responses" label and repainting the
System Overview panel always happen on the event-dispatch thread. The
background thread never touches Swing components directly.

12. InterruptedException
run() catches it, restores the flag with Thread.currentThread().interrupt(),
does NOT resolve the incident, calls listener.onInterrupted(id) and returns.
The incident stays ASSIGNED and the unit stays busy, which is a consistent
state, and the entry is removed from activeResponses so the response can be
started again. All running responses are interrupted when the window is
closed.

13. SAVE / LOAD POLICY WHILE THREADS ARE ACTIVE
File > Save and File > Load are rejected with a message while any response
simulation is running. Wait until the active count shows 0.

14. REPRODUCING THE TWO-CONCURRENT-RESPONSE TEST
a) Run java EmergencyResponseGUI.
b) Add Response Unit: U01 (Ambulance, speed 80, traffic 1.2) and
   U02 (Fire Engine, speed 70, traffic 1.1).
c) Report Incident: I01 (Medical, distance 10, patients 2, critical 1) and
   I02 (Fire, distance 12, affected area 50).
d) Enter I01 in Incident ID, click Dispatch Incident. Repeat for I02.
e) Enter I01, click Start Response. Immediately enter I02, click Start
   Response. The label shows "Active responses: 2".
f) While they run, click View All Units, Available Units or System Report;
   the GUI stays responsive.
g) Both incidents become RESOLVED independently (about 3.5 s each for
   severity 3), U01 and U02 become available, completed counts increase and
   the System Overview bars update.
Extra checks: Start Response on an OPEN incident is rejected; pressing Start
Response again for a running incident is rejected; Save/Load during a run is
rejected.

-------------------------------------------------------------------
ASSIGNMENT 3 README (unchanged functionality, kept for reference)
-------------------------------------------------------------------
Aarush Ganjoo
2025016

2.  EXACT COMMAND TO COMPILE THE PROGRAM
Go to the exact directory where the assignment folder is present and go inside the folder to src folder and run the following commands.
javac *.java

java EmergencyResponseGUI

EmergencyResponseGUI contains the main() method and starts the Swing
application.

4.  WORKING DIRECTORY AND PACKAGE INFORMATION Keep all required Java
    source files in the same project source directory. Run both commands
    from that directory.

The source files use the default package (no package declaration), so no
package-specific directory structure or classpath is required for the
commands above.

The Save and Load operations use a filename prefix. DispatchManager
appends the suffixes “_units.csv” and “_incidents.csv”. Keep the
generated CSV files in the location expected by DispatchManager when
loading. With the current implementation, use the same working directory
from which the application is run.

5.  MODEL, VIEW, AND CONTROLLER ORGANISATION The project follows a
    simple MVC-style organisation:

MODEL: The existing Assignment 2 classes represent the application data
and business logic. These include DispatchManager, the ResponseUnit
hierarchy (such as Ambulance, FireEngine, RepairVan, SearchDrone, and
EvacuationBus), and the Incident hierarchy (such as MedicalIncident,
FireIncident, InfrastructureIncident, SearchIncident, and
EvacuationIncident). DispatchManager manages units and incidents and
performs operations such as candidate evaluation, dispatch, resolution,
reporting, and persistence.

VIEW: EmergencyResponseGUI is the graphical view. It displays the
application window, input forms, operation buttons, incident selection
field, output area, File menu, and system overview panel.

CONTROLLER: The event listeners and action-handling methods in
EmergencyResponseGUI act as the controller. They read user input,
validate it, call the appropriate DispatchManager/model methods, show
results or errors, and refresh the system overview after relevant
operations. The controller logic is kept in the GUI class; there is no
separate controller class.

6.  SWING COMPONENTS AND LAYOUT MANAGERS USED Swing components used
    include:

-   JFrame for the main application window.
-   JPanel for grouping the input, operation, output, and summary areas.
-   JButton for application operations.
-   JLabel for field labels.
-   JTextField for unit, incident, and incident-ID input.
-   JTextArea for displaying output.
-   JScrollPane to make the output area scrollable.
-   JComboBox for selecting unit and incident types.
-   JSlider for selecting incident severity.
-   JCheckBox for special incident conditions.
-   JRadioButton and ButtonGroup for filtering incidents by status.
-   JMenuBar, JMenu, and JMenuItem for the File menu.
-   JOptionPane for forms, prompts, confirmations, and error messages.
-   BorderFactory and EmptyBorder for borders and spacing.

Layout managers used: - BorderLayout for arranging the main window and
major panels. - GridLayout for arranging input controls and operation
buttons.

7.  CUSTOM AWT DRAWING COMPONENT The inner class StatusSummaryPanel
    extends JPanel and overrides:

protected void paintComponent(Graphics g)

It calls super.paintComponent(g), creates a Graphics2D context, and
draws three horizontal summary bars: - Available Units - Busy Units -
Open Incidents

The values are obtained from DispatchManager. The bar lengths are scaled
relative to the largest displayed count. The Graphics2D context is
disposed after drawing. The panel is repainted after operations that
change the application state.

8.  REUSE OF THE ASSIGNMENT 2 MODEL AND COLLECTIONS The GUI reuses the
    existing Assignment 2 model classes instead of creating separate
    GUI-only versions of units, incidents, or dispatch logic.

EmergencyResponseGUI creates the appropriate response-unit or incident
subclass from the form input and passes the object to DispatchManager.
Preview Dispatch calls the existing candidate-display method. Dispatch
calls dispatchBestUnit(incidentId), and Resolve calls
resolveIncident(incidentId). The GUI also uses existing manager methods
to retrieve units and incidents, filter incidents by status, and
generate the system report.

The manager’s query methods return ArrayList collections for operations
such as available units, units sorted by distance, incidents sorted by
priority, and incidents filtered by status. These returned collections
are used by the GUI to display records. The GUI does not duplicate the
dispatch-selection or incident-resolution algorithms.

9.  PERSISTENCE FORMAT Persistence is handled by the existing
    DispatchManager methods:

saveState(String prefix) loadState(String prefix)

The application stores data in CSV (Comma-Separated Values) files. For
example, using the prefix “emergency” creates or loads:

emergency_units.csv emergency_incidents.csv

Enter the same prefix when loading that was used when saving. The CSV
files must remain available in the working location expected by
DispatchManager.

10. ASSUMPTIONS

-   The application is started through EmergencyResponseGUI.
-   All required .java files are compiled together from the project
    source directory.
-   Unit IDs and Incident IDs are used to identify records and perform
    incident operations.
-   Preview, Dispatch, and Resolve use the Incident ID in the Incident
    Selection field. If the field is empty, the application prompts for
    an ID.
-   Severity is selected from 1 to 5.
-   Numeric values must be valid and non-negative where applicable;
    maximum speed must be greater than zero.
-   The same filename prefix is used to save and later load the CSV
    state.
-   The CSV files are kept in the location expected by DispatchManager.
-   The GUI invokes the existing model/manager logic rather than
    implementing a second dispatch system.

11. TEST SCENARIO USED TO DEMONSTRATE THE PROGRAM The following
    end-to-end scenario was used to test the GUI:

12. Start the application using “java EmergencyResponseGUI”.

13. Add at least two response units using Add Response Unit. Enter valid
    IDs, names, speeds, and the required type-specific values.

14. Report at least two incidents using Report Incident. Enter valid
    IDs, descriptions, distances, incident types, severity values, and
    required incident details.

15. Use View All Units and View All Incidents to check that the records
    appear.

16. Use Available Units to check the available-unit list.

17. Select an OPEN incident and use Preview Dispatch to inspect the
    dispatch candidates.

18. Use Dispatch Incident and verify that a suitable unit is assigned
    and the system overview updates.

19. Use Resolve Incident for the assigned incident and verify that its
    status changes and the system overview updates.

20. Use Filter Incidents to view incidents by OPEN, ASSIGNED, and
    RESOLVED status.

21. Use System Report to display the manager’s report.

22. Use File > Save and enter the prefix “emergency”. Verify that the
    two CSV files are created.

23. Restart the application, use File > Load with the same prefix, and
    verify the loaded units and incidents using View All Units and View
    All Incidents.

The GUI operations and the Save/Load test were completed successfully.
