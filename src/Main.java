public class Main {
    public static void main(String[] args) throws Exception {
        String procName = args.length > 0 ? args[0] : "Process";
        SharedMemoryProcess process = new SharedMemoryProcess(procName);
        process.runProcess();
    }
}