import java.util.concurrent.locks.ReentrantLock;

public class MotorController {

    public static final int CEILING_PRIORITY = Thread.MAX_PRIORITY; 
    private final String name;
    private final ReentrantLock lock = new ReentrantLock(true); 
    private volatile Thread owner = null;
    private volatile int ownerOriginalPriority = Thread.NORM_PRIORITY;
    public MotorController(String name) {
        this.name = name;
    }

    public void acquire() throws InterruptedException {
        lock.lockInterruptibly();
        owner = Thread.currentThread();
        ownerOriginalPriority = owner.getPriority();
    }

    public void acquireWithCeiling() throws InterruptedException {
        acquire();
        ownerOriginalPriority = owner.getPriority();
        owner.setPriority(CEILING_PRIORITY);
        RobotLogger.log(owner.getName() + " priority raised to ceiling " + CEILING_PRIORITY
                + " on acquiring " + name);
    }

    public void release() {
        if (owner != null && owner == Thread.currentThread()) {
            int current = owner.getPriority();
            if (current != ownerOriginalPriority) {
                owner.setPriority(ownerOriginalPriority);
                RobotLogger.log(owner.getName() + " priority restored to "
                        + ownerOriginalPriority + " on releasing " + name);
            }
            owner = null;
        }
        lock.unlock();
    }
    public void operate(String operationName, long durationMs) throws InterruptedException {
        RobotLogger.log(Thread.currentThread().getName()
                + " operating motor [" + operationName + "] for " + durationMs + " ms");
        Thread.sleep(durationMs);
    }

    public String getOwnerName() {
        return owner != null ? owner.getName() : "none";
    }

    public void inheritPriority(int inheritedPriority) {
        if (owner != null && owner.getPriority() < inheritedPriority) {
            RobotLogger.log("Priority inheritance: " + owner.getName()
                    + " priority " + owner.getPriority() + " → " + inheritedPriority);
            owner.setPriority(inheritedPriority);
        }
    }


    public String getName() { return name; }
}
