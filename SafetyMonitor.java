public class SafetyMonitor extends Thread {
    public static final int PRIORITY = Thread.MAX_PRIORITY - 1; // 9
    private final MotorController motor;
    private final int cycles;
    private final int mode;
    private long totalWaitNs = 0;
    public SafetyMonitor(MotorController motor, int cycles, int mode) {
        super("SafetyMonitor-HIGH");
        setPriority(PRIORITY);
        this.motor = motor;
        this.cycles = cycles;
        this.mode = mode;
    }
    @Override
    public void run() {
        for (int c = 0; c < cycles; c++) {
            try {
                RobotLogger.log(getName() + " checking emergency condition (cycle " + (c+1) + ")");
                long waitStart = System.nanoTime();

                if (mode == 2) {
                    motor.acquireWithCeiling();
                } else {
                    // For inheritance mode, signal the motor before acquiring
                    if (mode == 1) {
                        motor.inheritPriority(getPriority());
                    }
                    motor.acquire();
                }

                totalWaitNs += System.nanoTime() - waitStart;

                RobotLogger.log(getName() + " ACQUIRED motor — executing emergency stop");
                motor.operate("EmergencyStop", 20);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                motor.release();
                RobotLogger.log(getName() + " released motor");
            }

            try { Thread.sleep(150); } catch (InterruptedException e) { return; }
        }
    }
    public long getTotalWaitNs() { return totalWaitNs; }
}
