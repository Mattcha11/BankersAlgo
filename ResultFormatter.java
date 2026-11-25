import java.util.Arrays;

/**
 * Builds the text shown in each of the result tabs.
 * Every method returns a String; the window decides where to show it.
 */
public final class ResultFormatter {

    private ResultFormatter() {
    }

    public static String initialResources(InputData data) {

        StringBuilder out = new StringBuilder();

        out.append("INITIAL RESOURCE CALCULATIONS\n");
        out.append("========================================\n\n");

        out.append("Total Resources:\n");
        out.append(Arrays.toString(data.total)).append("\n\n");

        out.append("Total Allocation per Resource:\n");
        out.append(Arrays.toString(data.totalAllocation)).append("\n\n");

        out.append("Formula:\n");
        out.append("Available = Total Resources - Total Allocation\n\n");

        out.append("Substituting the user's values:\n");

        out.append("Initial Available = ")
                .append(Arrays.toString(data.total))
                .append(" - ")
                .append(Arrays.toString(data.totalAllocation))
                .append("\n\n");

        out.append("Initial Available = ")
                .append(Arrays.toString(data.available))
                .append("\n\n");

        out.append("RESOURCE SUMMARY\n");
        out.append("----------------------------------------\n");

        for (int j = 0; j < data.resourceCount; j++) {

            out.append("R").append(j + 1)
                    .append(": ")
                    .append(data.total[j])
                    .append(" - ")
                    .append(data.totalAllocation[j])
                    .append(" = ")
                    .append(data.available[j])
                    .append("\n");

        }

        return out.toString();

    }

    public static String finalResults(
            InputData data,
            SimulationResult result
    ) {

        StringBuilder out = new StringBuilder();

        out.append("BANKER'S ALGORITHM - FINAL RESULTS\n");
        out.append("========================================\n\n");

        out.append("A. INITIAL RESOURCE SUMMARY\n");
        out.append("----------------------------------------\n");

        out.append("Total Resources: ")
                .append(Arrays.toString(data.total))
                .append("\n");

        out.append("Total Allocation: ")
                .append(Arrays.toString(data.totalAllocation))
                .append("\n");

        out.append("Initial Available: ")
                .append(Arrays.toString(data.available))
                .append("\n\n");

        out.append("B. NEED MATRIX\n");
        out.append("----------------------------------------\n");

        appendMatrix(out, data.need, data.processCount, data.resourceCount);

        out.append("\nC. SAFE SEQUENCE / COMPLETION ORDER\n");
        out.append("----------------------------------------\n");

        if (result.safe) {

            out.append("SAFE SEQUENCE: ");

            for (int k = 0; k < result.sequence.size(); k++) {

                int process = result.sequence.get(k);

                out.append("P").append(process + 1);

                if (k < result.sequence.size() - 1) {
                    out.append(" -> ");
                }

            }

            out.append("\n");

        } else {

            out.append("NO COMPLETE SAFE SEQUENCE EXISTS.\n");
            out.append("Partial completion order: ");

            if (result.sequence.isEmpty()) {
                out.append("None");
            } else {

                for (int k = 0; k < result.sequence.size(); k++) {

                    if (k > 0) {
                        out.append(" -> ");
                    }

                    out.append("P").append(result.sequence.get(k) + 1);

                }

            }

            out.append("\n");

            out.append("The above is only a partial completion order, ")
                    .append("NOT a safe sequence.\n");

        }

        out.append("\nD. SYSTEM STATUS\n");
        out.append("----------------------------------------\n");

        out.append("STATUS: ")
                .append(result.safe ? "SAFE" : "UNSAFE")
                .append("\n");

        out.append("Completed Processes: ")
                .append(result.completed)
                .append("\n");

        out.append("Unfinished Processes: ")
                .append(result.unfinished)
                .append("\n\n");

        out.append("COMPLETED PROCESS NAMES:\n");
        appendProcessNames(out, result.finish, true);

        out.append("\nUNFINISHED PROCESS NAMES:\n");
        appendProcessNames(out, result.finish, false);

        out.append("\nFINISH ARRAY:\n");

        for (int i = 0; i < data.processCount; i++) {

            out.append("Finish[P").append(i + 1)
                    .append("] = ")
                    .append(result.finish[i])
                    .append("\n");

        }

        return out.toString();

    }

    private static void appendMatrix(
            StringBuilder out,
            int[][] matrix,
            int rows,
            int columns
    ) {

        out.append(String.format("%-10s", "Process"));

        for (int j = 0; j < columns; j++) {
            out.append(String.format("%10s", "R" + (j + 1)));
        }

        out.append("\n");

        for (int i = 0; i < rows; i++) {

            out.append(String.format("%-10s", "P" + (i + 1)));

            for (int j = 0; j < columns; j++) {

                out.append(String.format("%10d", matrix[i][j]));

            }

            out.append("\n");

        }

    }

    private static void appendProcessNames(
            StringBuilder out,
            boolean[] finish,
            boolean completed
    ) {

        boolean found = false;

        for (int i = 0; i < finish.length; i++) {

            if (finish[i] == completed) {

                if (found) {
                    out.append(", ");
                }

                out.append("P").append(i + 1);
                found = true;

            }

        }

        if (!found) {
            out.append("None");
        }

        out.append("\n");

    }

    public static String formulas(
            InputData data,
            SimulationResult result
    ) {

        StringBuilder out = new StringBuilder();

        out.append("FORMULA EXPLANATIONS AND ACTUAL CALCULATIONS\n");
        out.append("============================================\n\n");

        // Formula 1: Need = Maximum - Allocation.

        out.append("1. NEED MATRIX\n");
        out.append("--------------------------------------------\n");

        out.append("Formula:\n");
        out.append("Need[i][j] = Maximum[i][j] - Allocation[i][j]\n\n");

        out.append("Explanation:\n");
        out.append("Need tells us how many additional units of each\n");
        out.append("resource a process still requires to finish.\n\n");

        for (int i = 0; i < data.processCount; i++) {

            out.append("P").append(i + 1).append(":\n");

            for (int j = 0; j < data.resourceCount; j++) {

                out.append("R").append(j + 1)
                        .append(": ")
                        .append(data.maximum[i][j])
                        .append(" - ")
                        .append(data.allocation[i][j])
                        .append(" = ")
                        .append(data.need[i][j])
                        .append("\n");

            }

        }

        out.append("\nCALCULATED NEED MATRIX:\n");

        appendMatrix(
                out, data.need, data.processCount, data.resourceCount
        );

        // Formula 2: Available.

        out.append("\n2. INITIAL AVAILABLE RESOURCES\n");
        out.append("--------------------------------------------\n");

        out.append("Formula:\n");
        out.append("Available[j] = Total[j] - TotalAllocation[j]\n\n");

        out.append("Explanation:\n");
        out.append("Available represents the resources that are not\n");
        out.append("currently allocated to any process.\n\n");

        for (int j = 0; j < data.resourceCount; j++) {

            out.append("R").append(j + 1)
                    .append(": ")
                    .append(data.total[j])
                    .append(" - ")
                    .append(data.totalAllocation[j])
                    .append(" = ")
                    .append(data.available[j])
                    .append("\n");

        }

        out.append("\nAvailable = ")
                .append(Arrays.toString(data.available))
                .append("\n");

        // Formula 3: Safety check.

        out.append("\n3. SAFETY CHECK\n");
        out.append("--------------------------------------------\n");

        out.append("Formula:\n");
        out.append("Need[i][j] <= Work[j]\n\n");

        out.append("Explanation:\n");
        out.append("A process can proceed only if its Need is less\n");
        out.append("than or equal to Work for EVERY resource.\n");
        out.append("If even one comparison fails, that process must wait.\n\n");

        for (int k = 0; k < result.sequence.size(); k++) {

            int i = result.sequence.get(k);

            out.append("P").append(i + 1).append(":\n");

            int[] workBefore = result.workBefore.get(k);

            for (int j = 0; j < data.resourceCount; j++) {

                out.append("R").append(j + 1)
                        .append(": ")
                        .append(data.need[i][j])
                        .append(" <= ")
                        .append(workBefore[j])
                        .append(" = ")
                        .append(data.need[i][j] <= workBefore[j])
                        .append("\n");

            }

            out.append("Result: P").append(i + 1)
                    .append(" can proceed.\n\n");

        }

        // Formula 4: Work update.

        out.append("\n4. WORK UPDATE\n");
        out.append("--------------------------------------------\n");

        out.append("Formula:\n");
        out.append("Work = Work + Allocation[i]\n\n");

        out.append("Explanation:\n");
        out.append("After a process completes, its allocated resources\n");
        out.append("are returned to the available resource pool.\n\n");

        for (int k = 0; k < result.sequence.size(); k++) {

            int i = result.sequence.get(k);

            out.append("P").append(i + 1).append(":\n");

            out.append("Previous Work = ")
                    .append(Arrays.toString(result.workBefore.get(k)))
                    .append("\n");

            out.append("Allocation = ")
                    .append(Arrays.toString(data.allocation[i]))
                    .append("\n");

            out.append("New Work = ")
                    .append(Arrays.toString(result.workAfter.get(k)))
                    .append("\n");

            out.append("Calculation:\n");

            for (int j = 0; j < data.resourceCount; j++) {

                out.append("R").append(j + 1)
                        .append(": ")
                        .append(result.workBefore.get(k)[j])
                        .append(" + ")
                        .append(data.allocation[i][j])
                        .append(" = ")
                        .append(result.workAfter.get(k)[j])
                        .append("\n");

            }

            out.append("\n");

        }

        // Formula 5: Finish.

        out.append("\n5. FINISH STATUS\n");
        out.append("--------------------------------------------\n");

        out.append("Formula:\n");
        out.append("Finish[i] = TRUE\n\n");

        out.append("Explanation:\n");
        out.append("When a process successfully completes, its Finish\n");
        out.append("status changes from FALSE to TRUE. A process that\n");
        out.append("cannot finish remains FALSE.\n\n");

        for (int i = 0; i < data.processCount; i++) {

            out.append("Finish[P").append(i + 1).append("] = ")
                    .append(result.finish[i])
                    .append("\n");

        }

        out.append("\nFINAL SYSTEM STATUS: ")
                .append(result.safe ? "SAFE" : "UNSAFE")
                .append("\n");

        return out.toString();

    }

    public static String simulationLog(
            InputData data,
            SimulationResult result
    ) {

        StringBuilder out = new StringBuilder();

        out.append(result.log);

        out.append("\n========================================\n");
        out.append("FINAL SIMULATION SUMMARY\n");
        out.append("========================================\n\n");

        out.append("Initial Work: ")
                .append(Arrays.toString(data.available))
                .append("\n");

        out.append("Final Work: ")
                .append(Arrays.toString(result.finalWork))
                .append("\n");

        out.append("Completed: ")
                .append(result.completed)
                .append("\n");

        out.append("Unfinished: ")
                .append(result.unfinished)
                .append("\n");

        out.append("System Status: ")
                .append(result.safe ? "SAFE" : "UNSAFE")
                .append("\n\n");

        out.append("IMPORTANT CONCEPT:\n");
        out.append("----------------------------------------\n");

        out.append("A process temporarily receives its remaining Need.\n");

        out.append("After successful completion, the process releases\n");
        out.append("the resources it was already holding (Allocation).\n\n");

        out.append("The final Work update is:\n");
        out.append("Work = Previous Work + Allocation[i]\n\n");

        out.append("This is why the algorithm does not permanently\n");
        out.append("subtract Need from Work during the safety check.\n");

        return out.toString();

    }

}
