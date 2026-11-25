import java.util.Arrays;

/**
 * The Banker's Algorithm safety check. Contains no UI code.
 */
public final class BankersAlgorithm {

    private BankersAlgorithm() {
    }

    public static SimulationResult execute(InputData data) {

        SimulationResult result = new SimulationResult(
                data.processCount, data.resourceCount
        );

        int[] work = data.available.clone();

        boolean[] finish = new boolean[data.processCount];

        result.initialWork = work.clone();

        StringBuilder log = new StringBuilder();

        log.append("BANKER'S ALGORITHM - EXECUTION TRACE\n");
        log.append("========================================\n\n");

        log.append("Initial Work = ")
                .append(Arrays.toString(work))
                .append("\n\n");

        log.append("Processes are checked in ascending order.\n");
        log.append("A process that cannot proceed is skipped temporarily.\n\n");

        int completed = 0;
        int pass = 1;

        while (completed < data.processCount) {

            boolean progress = false;

            log.append("\n----------------------------------------\n");
            log.append("PASS ").append(pass).append("\n");
            log.append("----------------------------------------\n");

            for (int i = 0; i < data.processCount; i++) {

                if (finish[i]) {
                    continue;
                }

                log.append("\nCHECKING P").append(i + 1).append("\n");
                log.append("----------------------------------------\n");

                log.append("Current Process: P").append(i + 1).append("\n");

                log.append("Need: ")
                        .append(Arrays.toString(data.need[i]))
                        .append("\n");

                log.append("Current Work: ")
                        .append(Arrays.toString(work))
                        .append("\n");

                boolean canProceed = true;

                log.append("\nRESOURCE COMPARISONS:\n");

                for (int j = 0; j < data.resourceCount; j++) {

                    boolean passes =
                            data.need[i][j] <= work[j];

                    log.append("R").append(j + 1)
                            .append(": Need = ")
                            .append(data.need[i][j])
                            .append(" <= Work = ")
                            .append(work[j])
                            .append(" : ")
                            .append(passes ? "PASS" : "FAIL")
                            .append("\n");

                    if (!passes) {
                        canProceed = false;
                    }

                }

                if (!canProceed) {

                    log.append("\nRESULT: P").append(i + 1)
                            .append(" MUST WAIT.\n");

                    log.append("At least one resource Need exceeds Work.\n");

                    log.append("Finish[P").append(i + 1)
                            .append("] = FALSE\n");

                    log.append("Work remains: ")
                            .append(Arrays.toString(work))
                            .append("\n");

                    continue;

                }

                // Process can proceed.
                // It temporarily receives its remaining Need.

                int[] workBefore = work.clone();

                int[] grantedNeed = data.need[i].clone();

                log.append("\nRESULT: P").append(i + 1)
                        .append(" CAN PROCEED.\n");

                log.append("Resources temporarily granted (Need): ")
                        .append(Arrays.toString(grantedNeed))
                        .append("\n");

                int[] workAfterGrant = new int[data.resourceCount];

                for (int j = 0; j < data.resourceCount; j++) {

                    workAfterGrant[j] =
                            work[j] + data.need[i][j];

                }

                log.append("Work after temporary Need grant: ")
                        .append(Arrays.toString(workAfterGrant))
                        .append("\n");

                log.append("P").append(i + 1)
                        .append(" successfully completes.\n");

                log.append("Resources returned (Allocation): ")
                        .append(Arrays.toString(data.allocation[i]))
                        .append("\n");

                // Work = Previous Work + Allocation[i].

                for (int j = 0; j < data.resourceCount; j++) {

                    work[j] += data.allocation[i][j];

                }

                // Mark process as finished.

                finish[i] = true;
                completed++;
                progress = true;

                result.sequence.add(i);
                result.workBefore.add(workBefore);
                result.workAfter.add(work.clone());
                result.workAfterGrant.add(workAfterGrant);

                log.append("Work before execution: ")
                        .append(Arrays.toString(workBefore))
                        .append("\n");

                log.append("Work after execution: ")
                        .append(Arrays.toString(work))
                        .append("\n");

                log.append("Finish[P").append(i + 1)
                        .append("] = TRUE\n");

                log.append("STATUS: COMPLETED\n");

            }

            if (!progress) {

                log.append("\nNO MORE PROCESSES CAN PROCEED.\n");
                log.append("The algorithm cannot complete all processes.\n");

                break;

            }

            pass++;

        }

        result.finalWork = work.clone();
        result.finish = finish.clone();
        result.completed = completed;
        result.unfinished = data.processCount - completed;
        result.safe = completed == data.processCount;
        result.log = log.toString();

        return result;

    }

}
