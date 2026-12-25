public class DispatchPolicy {
    private double lowFuelThreshold;
    private double lowFuelPenalty;
    private double lowBatteryThreshold;
    private double lowBatteryPenalty;
    private double lowWaterThreshold;
    private double lowWaterPenalty;
    private double lowSupplyThreshold;
    private double lowSupplyPenalty;

    public  DispatchPolicy(){
        this.lowFuelThreshold = 0.25;
        this.lowFuelPenalty = 12;
        this.lowBatteryThreshold = 0.30;
        this.lowBatteryPenalty = 15;
        this.lowWaterThreshold = 0.40;
        this.lowWaterPenalty = 20;
        this.lowSupplyThreshold = 0.25;
        this.lowSupplyPenalty = 10;
    }
    public double getLowFuelThreshold() {
        return lowFuelThreshold;
    }

    public double getLowFuelPenalty() {
        return lowFuelPenalty;
    }

    public double getLowBatteryThreshold() {
        return lowBatteryThreshold;
    }

    public double getLowBatteryPenalty() {
        return lowBatteryPenalty;
    }

    public double getLowWaterThreshold() {
        return lowWaterThreshold;
    }

    public double getLowWaterPenalty() {
        return lowWaterPenalty;
    }

    public double getLowSupplyThreshold() {
        return lowSupplyThreshold;
    }

    public double getLowSupplyPenalty() {
        return lowSupplyPenalty;
    }

    public void setLowFuelThreshold(double value) {
        lowFuelThreshold = value;
    }

    public void setLowFuelPenalty(double value) {
        lowFuelPenalty = value;
    }

    public void setLowBatteryThreshold(double value) {
        lowBatteryThreshold = value;
    }

    public void setLowBatteryPenalty(double value) {
        lowBatteryPenalty = value;
    }

    public void setLowWaterThreshold(double value) {
        lowWaterThreshold = value;
    }

    public void setLowWaterPenalty(double value) {
        lowWaterPenalty = value;
    }

    public void setLowSupplyThreshold(double value) {
        lowSupplyThreshold = value;
    }

    public void setLowSupplyPenalty(double value) {
        lowSupplyPenalty = value;
    }
}
