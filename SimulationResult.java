import java.util.ArrayList;
import java.util.List;

/**
 * Holds everything produced by one run of the Banker's Algorithm.
 */
public class SimulationResult {

    boolean safe;

    int completed;
    int unfinished;

    boolean[] finish;

    int[] initialWork;
    int[] finalWork;

    List<Integer> sequence = new ArrayList<>();

    List<int[]> workBefore = new ArrayList<>();
    List<int[]> workAfter = new ArrayList<>();
    List<int[]> workAfterGrant = new ArrayList<>();

    String log;

    SimulationResult(int processes, int resources) {

        finish = new boolean[processes];

    }

}
