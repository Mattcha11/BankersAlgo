/**
 * Holds the validated user input and the values derived from it
 * (Need matrix, total allocation, initial Available).
 */
public class InputData {

    int processCount;
    int resourceCount;

    int[] total;
    int[] totalAllocation;
    int[] available;

    int[][] allocation;
    int[][] maximum;
    int[][] need;

    InputData(int processes, int resources) {

        processCount = processes;
        resourceCount = resources;

        total = new int[resources];
        totalAllocation = new int[resources];
        available = new int[resources];

        allocation = new int[processes][resources];
        maximum = new int[processes][resources];
        need = new int[processes][resources];

    }

}
