public class MotionPlanner extends Thread {

    public static final int PRIORITY = Thread.NORM_PRIORITY + 2; 
    private final MotorController motor;
    private final int cycles;
    private final int mode;

    public MotionPlanner(MotorController motor, int cycles, int mode) {
        super("MotionPlanner-MED");
        setPriority(PRIORITY);
        this.motor = motor;
        this.cycles = cycles;
        this.mode = mode;
    }

    @Override
    public void run() {
        for (int c = 0; c < cycles; c++) {
            try {
                RobotLogger.log(getName() + " planning movement (cycle " + (c+1) + ")");

                // Medium thread does independent computation before acquiring motor
                Thread.sleep(30);

                if (mode == 2) {
                    motor.acquireWithCeiling();
                } else {
                    motor.acquire();
                }

                RobotLogger.log(getName() + " ACQUIRED motor — sending movement command");
                motor.operate("MoveArm", 40);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                motor.release();
                RobotLogger.log(getName() + " released motor");
            }

            try { Thread.sleep(120); } catch (InterruptedException e) { return; }
        }
    }
}
