public class IncidentResponseTask implements Runnable {
    private final DispatchManager manager;
    private final String incidentId;
    private final long delayMillis;
    private final ResponseListener listener;

    public IncidentResponseTask(DispatchManager manager, String incidentId,
                                long delayMillis, ResponseListener listener) {
        this.manager = manager;
        this.incidentId = incidentId;
        this.delayMillis = delayMillis;
        this.listener = listener;
    }

    @Override
    public void run() {
        listener.onStarted(incidentId);
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            listener.onInterrupted(incidentId);
            return;
        }
        try {
            manager.resolveIncident(incidentId);
            listener.onResolved(incidentId);
        } catch (RuntimeException e) {
            listener.onFailed(incidentId, e.getMessage());
        }
    }
}
