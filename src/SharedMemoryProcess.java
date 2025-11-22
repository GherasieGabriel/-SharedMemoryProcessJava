import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class SharedMemoryProcess {

    private static final String SHARED_FILE = "shared_memory.dat";
    private static final int FILE_SIZE = 4; // enough to store an int
    private static final Semaphore semaphore = new Semaphore(1);

    private final String processName;

    public SharedMemoryProcess(String processName) {
        this.processName = processName;
    }

    public void runProcess() throws Exception {
        RandomAccessFile memoryFile = new RandomAccessFile(SHARED_FILE, "rw");
        memoryFile.setLength(FILE_SIZE);
        MappedByteBuffer buffer = memoryFile.getChannel().map(FileChannel.MapMode.READ_WRITE, 0, FILE_SIZE);

        Random random = new Random();
        int currentNumber = 0;

        while (currentNumber < 1000) {
            semaphore.acquire();

            buffer.position(0);
            currentNumber = buffer.getInt();

            int coin = random.nextInt(2) + 1;
            if (coin == 2 && currentNumber < 1000) {
                currentNumber++;
                buffer.position(0);
                buffer.putInt(currentNumber);
                System.out.println(processName + " wrote: " + currentNumber);
            }

            semaphore.release();

            Thread.sleep(100);
        }

        memoryFile.close();
    }

    public static void main(String[] args) throws Exception {
        String procName = args.length > 0 ? args[0] : "Process";
        SharedMemoryProcess process = new SharedMemoryProcess(procName);
        process.runProcess();
    }
}
