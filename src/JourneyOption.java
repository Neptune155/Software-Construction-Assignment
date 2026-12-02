public class JourneyOption {

    private int totalDurationMinutes;
    private double totalFare;
    private int transferCount;
    private boolean stepFreeAccessible;

    public JourneyOption(
            int totalDurationMinutes,
            double totalFare,
            int transferCount,
            boolean stepFreeAccessible) {

        this.totalDurationMinutes = totalDurationMinutes;
        this.totalFare = totalFare;
        this.transferCount = transferCount;
        this.stepFreeAccessible = stepFreeAccessible;
    }

    public int getTotalDurationMinutes() {
        return totalDurationMinutes;
    }

    public double getTotalFare() {
        return totalFare;
    }

    public int getTransferCount() {
        return transferCount;
    }

    public boolean isStepFreeAccessible() {
        return stepFreeAccessible;
    }
}