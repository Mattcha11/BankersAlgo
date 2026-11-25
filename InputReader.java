import javax.swing.table.DefaultTableModel;

/**
 * Reads the values typed into the input tables, validates them,
 * and computes Need, total allocation, and initial Available.
 */
public final class InputReader {

    private InputReader() {
    }

    private static int parseCell(Object value, String cellName) {

        if (value == null || value.toString().trim().isEmpty()) {
            return 0;
        }

        String input = value.toString().trim();

        try {

            if (!input.matches("\\d+")) {
                throw new NumberFormatException();
            }

            return Integer.parseInt(input);

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    cellName + " must contain a non-negative whole number."
            );

        }

    }

    public static InputData read(
            DefaultTableModel totalModel,
            DefaultTableModel allocationModel,
            DefaultTableModel maximumModel,
            int processCount,
            int resourceCount
    ) {

        InputData data = new InputData(
                processCount, resourceCount
        );

        // Read total resources.

        for (int j = 0; j < resourceCount; j++) {

            data.total[j] = parseCell(
                    totalModel.getValueAt(0, j + 1),
                    "Total Resources R" + (j + 1)
            );

        }

        // Read allocation and maximum matrices.

        for (int i = 0; i < processCount; i++) {

            for (int j = 0; j < resourceCount; j++) {

                data.allocation[i][j] = parseCell(
                        allocationModel.getValueAt(i, j + 1),
                        "Allocation P" + (i + 1)
                                + ", R" + (j + 1)
                );

                data.maximum[i][j] = parseCell(
                        maximumModel.getValueAt(i, j + 1),
                        "Maximum P" + (i + 1)
                                + ", R" + (j + 1)
                );

                // Allocation must not exceed Maximum.

                if (data.allocation[i][j] > data.maximum[i][j]) {

                    throw new IllegalArgumentException(
                            "Allocation of P" + (i + 1)
                                    + " for R" + (j + 1)
                                    + " cannot exceed its Maximum."
                    );

                }

                // Maximum must not exceed Total Resources.

                if (data.maximum[i][j] > data.total[j]) {

                    throw new IllegalArgumentException(
                            "Maximum of P" + (i + 1)
                                    + " for R" + (j + 1)
                                    + " cannot exceed Total Resources."
                    );

                }

                // Calculate Need.

                data.need[i][j] =
                        data.maximum[i][j]
                                - data.allocation[i][j];

            }

        }

        // Calculate total allocation for each resource.

        for (int j = 0; j < resourceCount; j++) {

            for (int i = 0; i < processCount; i++) {

                data.totalAllocation[j] +=
                        data.allocation[i][j];

            }

            // Total allocation must not exceed total resources.

            if (data.totalAllocation[j] > data.total[j]) {

                throw new IllegalArgumentException(
                        "Total Allocation for R" + (j + 1)
                                + " exceeds Total Resources.\n"
                                + "Total: " + data.total[j]
                                + ", Allocated: "
                                + data.totalAllocation[j]
                );

            }

            // Initial Available = Total - Total Allocation.

            data.available[j] =
                    data.total[j] - data.totalAllocation[j];

        }

        return data;

    }

}
