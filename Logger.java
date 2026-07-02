
public class Logger extends Thread {

    public static final int PRIORITY = Thread.MIN_PRIORITY + 1; // 2
    private final MotorController motor;
    private final int cycles;
    private final int mode;
    public Logger(MotorController motor, int cycles, int mode) {
        super("Logger-LOW");
        setPriority(PRIORITY);
        this.motor = motor;
        this.cycles = cycles;
        this.mode = mode;
    }
    @Override
    public void run() {
        for (int c = 0; c < cycles; c++) {
            try {
                RobotLogger.log(getName() + " attempting to log system state (cycle " + (c+1) + ")");

                if (mode == 2) {
                    motor.acquireWithCeiling();
                } else {
                    motor.acquire();
                }

                RobotLogger.log(getName() + " ACQUIRED motor — logging (holding for 200 ms)");

                // Long critical section — this causes inversion when mode=0
                motor.operate("LogSystemState", 200);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                motor.release();
                RobotLogger.log(getName() + " released motor");
            }

            try { Thread.sleep(250); } catch (InterruptedException e) { return; }
        }
    }
}
