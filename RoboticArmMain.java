import java.util.ArrayList;
import java.util.List;
public class RoboticArmMain {
    private static final int CYCLES = 5;
    private static final int PERF_RUNS = 10;
    public static void main(String[] args) throws InterruptedException {

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   Real-Time Robotic Arm Controller Simulation        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        // Task 1 & 2: Basic implementation and synchronisation 
        System.out.println("TASK 1 & 2: Basic Multi-Threaded + Synchronisation");
        runScenario("Baseline (no protocol)", 0, 1, false);

        // Task 3: Priority inversion demonstration
        System.out.println("\nTASK 3: Priority Inversion Demonstration");
        long inversionWait = runScenario("Priority Inversion", 0, CYCLES, true);

        //Task 4: Priority inheritance 
        System.out.println("\nTASK 4: Priority Inheritance Protocol");
        long inheritWait = runScenario("Priority Inheritance", 1, CYCLES, true);

        // Task 5: Priority ceiling 
        System.out.println("\nTASK 5: Priority Ceiling Protocol ");
        long ceilingWait = runScenario("Priority Ceiling", 2, CYCLES, true);

        // ── Task 6: Performance evaluation ──
        System.out.println("\nTASK 6: Performance Evaluation (avg over " + PERF_RUNS + " runs)");
        performanceEvaluation();
    }
    private static long runScenario(String label, int mode, int cycles, boolean verbose)
            throws InterruptedException {

        if (verbose) {
            System.out.printf("%n--- %s ---%n", label);
        }

        MotorController motor = new MotorController("ArmMotor");
        SafetyMonitor safety  = new SafetyMonitor(motor, cycles, mode);
        MotionPlanner  planner = new MotionPlanner(motor, cycles, mode);
        Logger         logger  = new Logger(motor, cycles, mode);

        long start = System.nanoTime();
        logger.start();
        Thread.sleep(10); // Give logger time to acquire lock
        safety.start();
        planner.start();
        safety.join();
        planner.join();
        logger.join();
        long elapsed = System.nanoTime() - start;
        long waitMs = safety.getTotalWaitNs() / 1_000_000;
        RobotLogger.log(String.format("[%s] SafetyMonitor total wait = %d ms | Total elapsed = %d ms",
                label, waitMs, elapsed / 1_000_000));

        return safety.getTotalWaitNs();
    }
    private static void performanceEvaluation() throws InterruptedException {

        String[] labels = {"No Protocol (Inversion)", "Priority Inheritance", "Priority Ceiling"};
        int[] modes = {0, 1, 2};
        long[] avgWaits = new long[3];

        for (int m = 0; m < 3; m++) {
            List<Long> waits = new ArrayList<>();
            for (int run = 0; run < PERF_RUNS; run++) {
                MotorController motor = new MotorController("ArmMotor");
                SafetyMonitor safety  = new SafetyMonitor(motor, CYCLES, modes[m]);
                MotionPlanner  planner = new MotionPlanner(motor, CYCLES, modes[m]);
                Logger         logger  = new Logger(motor, CYCLES, modes[m]);

                logger.start(); Thread.sleep(10);
                safety.start(); planner.start();

                safety.join(); planner.join(); logger.join();
                waits.add(safety.getTotalWaitNs());
            }
            avgWaits[m] = waits.stream().mapToLong(Long::longValue).sum() / PERF_RUNS / 1_000_000;
        }

        System.out.println("\n┌─────────────────────────────┬───────────────────────┐");
        System.out.println("│   Protocol                    │ Avg SafetyMonitor     │");
        System.out.println("│                               │ Wait Time (ms)        │");
        System.out.println("├─────────────────────────--────┼───────────────────────┤");
        for (int m = 0; m < 3; m++) {
            System.out.printf("│ %-27s │ %-21d │%n", labels[m], avgWaits[m]);
        }
        System.out.println("└────────────────────────────--─┴───────────────────────┘");

        System.out.println("\nInterpretation:");
        System.out.printf("  Priority Inheritance reduced wait by ~%d ms vs baseline.%n",
                avgWaits[0] - avgWaits[1]);
        System.out.printf("  Priority Ceiling    reduced wait by ~%d ms vs baseline.%n",
                avgWaits[0] - avgWaits[2]);
    }
}
