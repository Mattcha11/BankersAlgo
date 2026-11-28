import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

/**
 * The main Swing window: builds the interface, handles button clicks,
 * and shows results. The algorithm, input parsing, and text formatting
 * live in their own classes.
 */
public class BankersFrame extends JFrame {

    private static final int MAX_ITEMS = 100;

    private JSpinner processSpinner;
    private JSpinner resourceSpinner;

    private JTable totalTable;
    private JTable allocationTable;
    private JTable maximumTable;

    private DefaultTableModel totalModel;
    private DefaultTableModel allocationModel;
    private DefaultTableModel maximumModel;

    private JPanel inputTablesPanel;

    private JTextArea initialOutput;
    private JTextArea resultOutput;
    private JTextArea formulaOutput;
    private JTextArea simulationLog;

    private JTable workProgressTable;
    private DefaultTableModel workProgressModel;

    private JLabel statusLabel;
    private JLabel processCountLabel;
    private JLabel resourceCountLabel;

    private int processCount = 5;
    private int resourceCount = 3;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public BankersFrame() {

        setTitle("Banker's Algorithm | Deadlock Avoidance Simulator");
        setSize(1250, 850);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            for (UIManager.LookAndFeelInfo info :
                    UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        buildInterface();
        resizeTables(5, 3);

    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void buildInterface() {

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.BACKGROUND);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BACKGROUND);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(18, 22, 22, 22));

        content.add(createControlPanel());
        content.add(Box.createVerticalStrut(18));

        content.add(createInputSection());
        content.add(Box.createVerticalStrut(18));

        content.add(createOutputSection());

        JScrollPane mainScroll = new JScrollPane(content);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(18);
        mainScroll.getHorizontalScrollBar().setUnitIncrement(18);

        root.add(mainScroll, BorderLayout.CENTER);

        setContentPane(root);

    }

    // =========================================================
    // HEADER
    // =========================================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("BANKER'S ALGORITHM");
        title.setForeground(Theme.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel subtitle = new JLabel(
                "Deadlock Avoidance Simulator | Operating Systems"
        );
        subtitle.setForeground(new Color(200, 211, 235));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JLabel badge = new JLabel("JAVA SWING");
        badge.setForeground(Theme.WHITE);
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setOpaque(true);
        badge.setBackground(new Color(77, 94, 160));
        badge.setBorder(new EmptyBorder(9, 15, 9, 15));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        return header;

    }

    // =========================================================
    // CONTROL PANEL
    // =========================================================

    private JPanel createControlPanel() {

        JPanel panel = UIFactory.createCard("PROCESS AND RESOURCE SETTINGS");
        panel.setLayout(new BorderLayout(12, 12));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        controls.setBackground(Theme.WHITE);

        processSpinner = new JSpinner(
                new SpinnerNumberModel(5, 1, Theme.MAX_ITEMS, 1)
        );

        resourceSpinner = new JSpinner(
                new SpinnerNumberModel(3, 1, Theme.MAX_ITEMS, 1)
        );

        controls.add(UIFactory.createControlLabel("Processes:"));
        controls.add(processSpinner);

        controls.add(UIFactory.createControlLabel("Resources:"));
        controls.add(resourceSpinner);

        JButton generateButton = UIFactory.createButton(
                "Generate Processes and Resources", Theme.BLUE
        );

        JButton addProcessButton = UIFactory.createButton(
                "+ Add Process", Theme.PURPLE
        );

        JButton removeProcessButton = UIFactory.createButton(
                "- Remove Process", Theme.RED
        );

        JButton addResourceButton = UIFactory.createButton(
                "+ Add Resource", Theme.TEAL
        );

        JButton removeResourceButton = UIFactory.createButton(
                "- Remove Resource", Theme.RED
        );

        JButton runButton = UIFactory.createButton(
                "Calculate and Run Simulation", Theme.GREEN
        );

        JButton resetButton = UIFactory.createButton(
                "Reset", Theme.NAVY
        );

        JButton loadSampleButton = UIFactory.createButton(
                "Load Sample Data", Theme.BLUE
        );

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttons.setBackground(Theme.WHITE);

        buttons.add(generateButton);
        buttons.add(addProcessButton);
        buttons.add(removeProcessButton);
        buttons.add(addResourceButton);
        buttons.add(removeResourceButton);
        buttons.add(runButton);
        buttons.add(resetButton);
        buttons.add(loadSampleButton);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);

        generateButton.addActionListener(e -> {
            resizeTables(
                    (int) processSpinner.getValue(),
                    (int) resourceSpinner.getValue()
            );
        });

        addProcessButton.addActionListener(e -> changeProcesses(1));
        removeProcessButton.addActionListener(e -> changeProcesses(-1));

        addResourceButton.addActionListener(e -> changeResources(1));
        removeResourceButton.addActionListener(e -> changeResources(-1));

        runButton.addActionListener(e -> runSimulation());

        resetButton.addActionListener(e -> resetApplication());

        loadSampleButton.addActionListener(e -> loadSampleData());

        return panel;

    }

    // =========================================================
    // INPUT TABLE SECTION
    // =========================================================

    private JPanel createInputSection() {

        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);

        JLabel heading = new JLabel("RESOURCE INPUT TABLES");
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));
        heading.setForeground(Theme.NAVY);

        JLabel description = new JLabel(
                "Enter Total Resources, Allocation, and Maximum values. "
                + "Need and Available are calculated automatically."
        );

        description.setForeground(Theme.MUTED);
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(4));
        headingPanel.add(description);

        inputTablesPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        inputTablesPanel.setOpaque(false);

        section.add(headingPanel, BorderLayout.NORTH);
        section.add(inputTablesPanel, BorderLayout.CENTER);

        return section;

    }

    private void rebuildInputCards() {

        inputTablesPanel.removeAll();

        inputTablesPanel.add(
                UIFactory.createTableCard("TOTAL RESOURCES", totalTable, Theme.BLUE)
        );

        inputTablesPanel.add(
                UIFactory.createTableCard("ALLOCATION MATRIX", allocationTable, Theme.PURPLE)
        );

        inputTablesPanel.add(
                UIFactory.createTableCard("MAXIMUM MATRIX", maximumTable, Theme.TEAL)
        );

        inputTablesPanel.revalidate();
        inputTablesPanel.repaint();

    }

    // =========================================================
    // OUTPUT SECTION
    // =========================================================

    private JPanel createOutputSection() {

        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);

        JLabel heading = new JLabel("SIMULATION RESULTS");
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));
        heading.setForeground(Theme.NAVY);

        statusLabel = new JLabel("  WAITING FOR SIMULATION  ");
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(225, 232, 245));
        statusLabel.setForeground(Theme.NAVY);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setOpaque(false);
        headingPanel.add(heading, BorderLayout.WEST);
        headingPanel.add(statusLabel, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        initialOutput = UIFactory.createOutputArea();
        resultOutput = UIFactory.createOutputArea();
        formulaOutput = UIFactory.createOutputArea();
        simulationLog = UIFactory.createOutputArea();

        workProgressModel = new DefaultTableModel(
                new Object[]{
                        "Step", "Process", "Work Before",
                        "Allocation Returned", "Updated Work"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        workProgressTable = new JTable(workProgressModel);
        workProgressTable.setRowHeight(30);
        workProgressTable.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        workProgressTable.setForeground(Theme.TEXT);
        workProgressTable.setBackground(Theme.WHITE);
        workProgressTable.setGridColor(new Color(225, 230, 240));
        workProgressTable.setShowGrid(true);
        workProgressTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader workHeader = workProgressTable.getTableHeader();
        workHeader.setBackground(Theme.NAVY);
        workHeader.setForeground(Theme.WHITE);
        workHeader.setFont(new Font("SansSerif", Font.BOLD, 11));
        workHeader.setReorderingAllowed(false);

        workProgressTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        workProgressTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        workProgressTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        workProgressTable.getColumnModel().getColumn(3).setPreferredWidth(190);
        workProgressTable.getColumnModel().getColumn(4).setPreferredWidth(160);

        JPanel workProgressPanel = new JPanel(new BorderLayout(0, 8));
        workProgressPanel.setBackground(Theme.WHITE);
        workProgressPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel workProgressHeading = new JLabel("WORK PROGRESS TABLE");
        workProgressHeading.setForeground(Theme.NAVY);
        workProgressHeading.setFont(new Font("SansSerif", Font.BOLD, 14));

        JScrollPane workProgressScroll = new JScrollPane(workProgressTable);
        workProgressScroll.setBorder(new LineBorder(new Color(220, 227, 240)));
        workProgressScroll.setPreferredSize(new Dimension(900, 190));

        workProgressPanel.add(workProgressHeading, BorderLayout.NORTH);
        workProgressPanel.add(workProgressScroll, BorderLayout.CENTER);

        JPanel finalResultsPanel = new JPanel(new BorderLayout(0, 10));
        finalResultsPanel.setBackground(Theme.WHITE);
        finalResultsPanel.add(workProgressPanel, BorderLayout.NORTH);
        finalResultsPanel.add(UIFactory.createOutputScroll(resultOutput), BorderLayout.CENTER);

        tabs.addTab("Initial Resources", UIFactory.createOutputScroll(initialOutput));
        tabs.addTab("Final Results", finalResultsPanel);
        tabs.addTab("Formula Explanations", UIFactory.createOutputScroll(formulaOutput));
        tabs.addTab("Step-by-Step Log", UIFactory.createOutputScroll(simulationLog));

        section.add(headingPanel, BorderLayout.NORTH);
        section.add(tabs, BorderLayout.CENTER);

        return section;

    }

    // =========================================================
    // DYNAMIC TABLE GENERATION
    // =========================================================

    private void resizeTables(int newProcesses, int newResources) {

        if (newProcesses < 1 || newResources < 1
                || newProcesses > Theme.MAX_ITEMS
                || newResources > Theme.MAX_ITEMS) {

            showError("Process and resource counts must be between 1 and "
                    + Theme.MAX_ITEMS + ".");

            return;
        }

        String[][] oldTotal = snapshot(totalModel);
        String[][] oldAllocation = snapshot(allocationModel);
        String[][] oldMaximum = snapshot(maximumModel);

        processCount = newProcesses;
        resourceCount = newResources;

        String[] totalColumns = createResourceLabels();
        String[] processColumns = createProcessColumns();

        totalModel = new DefaultTableModel(
                new Object[]{"Resource", totalColumns[0]}, 0
        );

        Object[] totalHeaders = new Object[resourceCount + 1];
        totalHeaders[0] = "Resource";

        for (int j = 0; j < resourceCount; j++) {
            totalHeaders[j + 1] = "R" + (j + 1);
        }

        totalModel.setColumnIdentifiers(totalHeaders);

        Object[] totalRow = new Object[resourceCount + 1];
        totalRow[0] = "Total";

        for (int j = 0; j < resourceCount; j++) {
            totalRow[j + 1] = getSnapshotValue(oldTotal, 0, j + 1);
        }

        totalModel.addRow(totalRow);

        allocationModel = createMatrixModel(
                processColumns, oldAllocation
        );

        maximumModel = createMatrixModel(
                processColumns, oldMaximum
        );

        totalTable = UIFactory.createTable(totalModel);
        allocationTable = UIFactory.createTable(allocationModel);
        maximumTable = UIFactory.createTable(maximumModel);

        UIFactory.configureTable(totalTable);
        UIFactory.configureTable(allocationTable);
        UIFactory.configureTable(maximumTable);

        processSpinner.setValue(processCount);
        resourceSpinner.setValue(resourceCount);

        rebuildInputCards();

        if (statusLabel != null) {
            statusLabel.setText("  INPUT UPDATED  ");
            statusLabel.setBackground(Theme.LIGHT_BLUE);
            statusLabel.setForeground(Theme.BLUE);
        }

    }

    private DefaultTableModel createMatrixModel(
            String[] columns,
            String[][] oldData
    ) {

        Object[] headers = new Object[resourceCount + 1];
        headers[0] = "Process";

        for (int j = 0; j < resourceCount; j++) {
            headers[j + 1] = "R" + (j + 1);
        }

        DefaultTableModel model = new DefaultTableModel(headers, 0);

        for (int i = 0; i < processCount; i++) {

            Object[] row = new Object[resourceCount + 1];
            row[0] = "P" + (i + 1);

            for (int j = 0; j < resourceCount; j++) {
                row[j + 1] = getSnapshotValue(oldData, i, j + 1);
            }

            model.addRow(row);

        }

        return model;

    }

    private String[] createResourceLabels() {

        String[] labels = new String[resourceCount];

        for (int j = 0; j < resourceCount; j++) {
            labels[j] = "R" + (j + 1);
        }

        return labels;

    }

    private String[] createProcessColumns() {

        String[] labels = new String[processCount];

        for (int i = 0; i < processCount; i++) {
            labels[i] = "P" + (i + 1);
        }

        return labels;

    }

    private String[][] snapshot(DefaultTableModel model) {

        if (model == null) {
            return new String[0][0];
        }

        String[][] data = new String[model.getRowCount()][model.getColumnCount()];

        for (int i = 0; i < model.getRowCount(); i++) {
            for (int j = 0; j < model.getColumnCount(); j++) {

                Object value = model.getValueAt(i, j);
                data[i][j] = value == null ? "" : value.toString();

            }
        }

        return data;

    }

    private String getSnapshotValue(
            String[][] data,
            int row,
            int column
    ) {

        if (row < data.length && column < data[row].length) {
            return data[row][column];
        }

        return "";

    }

    // =========================================================
    // ADD AND REMOVE PROCESSES
    // =========================================================

    private void changeProcesses(int amount) {

        int newCount = processCount + amount;

        if (newCount < 1 || newCount > Theme.MAX_ITEMS) {
            showError("Processes must remain between 1 and "
                    + Theme.MAX_ITEMS + ".");
            return;
        }

        resizeTables(newCount, resourceCount);

    }

    // =========================================================
    // ADD AND REMOVE RESOURCES
    // =========================================================

    private void changeResources(int amount) {

        int newCount = resourceCount + amount;

        if (newCount < 1 || newCount > Theme.MAX_ITEMS) {
            showError("Resources must remain between 1 and "
                    + Theme.MAX_ITEMS + ".");
            return;
        }

        resizeTables(processCount, newCount);

    }

    // =========================================================
    // INPUT READING AND VALIDATION
    // =========================================================

    private void stopEditing() {

        if (totalTable.isEditing()) {
            totalTable.getCellEditor().stopCellEditing();
        }

        if (allocationTable.isEditing()) {
            allocationTable.getCellEditor().stopCellEditing();
        }

        if (maximumTable.isEditing()) {
            maximumTable.getCellEditor().stopCellEditing();
        }

    }

    private InputData readInput() {

        stopEditing();

        return InputReader.read(
                totalModel,
                allocationModel,
                maximumModel,
                processCount,
                resourceCount
        );

    }

    private void showText(JTextArea area, String text) {

        area.setText(text);
        area.setCaretPosition(0);

    }

    // =========================================================
    // RUN BANKER'S ALGORITHM
    // =========================================================

    private void runSimulation() {

        try {

            InputData data = readInput();

            SimulationResult result = BankersAlgorithm.execute(data);

            showText(initialOutput, ResultFormatter.initialResources(data));
            showText(resultOutput, ResultFormatter.finalResults(data, result));
            displayWorkProgress(data, result);
            showText(formulaOutput, ResultFormatter.formulas(data, result));
            showText(simulationLog, ResultFormatter.simulationLog(data, result));

            if (result.safe) {

                statusLabel.setText("  SAFE STATE  ");
                statusLabel.setBackground(new Color(216, 245, 226));
                statusLabel.setForeground(Theme.GREEN);

            } else {

                statusLabel.setText("  UNSAFE STATE  ");
                statusLabel.setBackground(new Color(255, 225, 228));
                statusLabel.setForeground(Theme.RED);

            }

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Input Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "An unexpected error occurred:\n" + ex.getMessage(),
                    "Simulation Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    private void displayWorkProgress(
            InputData data,
            SimulationResult result
    ) {

        workProgressModel.setRowCount(0);

        // Step 0: Initial Work before any process completes.
        workProgressModel.addRow(new Object[]{
                "0",
                "Initial",
                "—",
                "—",
                Arrays.toString(data.available)
        });

        // Add one row for every process that successfully completes.
        for (int k = 0; k < result.sequence.size(); k++) {

            int processIndex = result.sequence.get(k);

            workProgressModel.addRow(new Object[]{
                    String.valueOf(k + 1),
                    "P" + (processIndex + 1),
                    Arrays.toString(result.workBefore.get(k)),
                    Arrays.toString(data.allocation[processIndex]),
                    Arrays.toString(result.workAfter.get(k))
            });

        }

        workProgressTable.revalidate();
        workProgressTable.repaint();

    }

    // =========================================================
    // RESET
    // =========================================================

    private void resetApplication() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Reset all tables and simulation results?",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        stopEditing();

        totalModel = null;
        allocationModel = null;
        maximumModel = null;

        processSpinner.setValue(5);
        resourceSpinner.setValue(3);

        resizeTables(5, 3);

        for (int j = 0; j < resourceCount; j++) {
            totalModel.setValueAt("", 0, j + 1);
        }

        for (int i = 0; i < processCount; i++) {
            for (int j = 0; j < resourceCount; j++) {
                allocationModel.setValueAt("", i, j + 1);
                maximumModel.setValueAt("", i, j + 1);
            }
        }

        initialOutput.setText("Run the simulation to view results.");
        resultOutput.setText("Run the simulation to view results.");
        formulaOutput.setText("Run the simulation to view results.");
        simulationLog.setText("Run the simulation to view results.");
        workProgressModel.setRowCount(0);

        statusLabel.setText("  WAITING FOR SIMULATION  ");
        statusLabel.setBackground(new Color(225, 232, 245));
        statusLabel.setForeground(Theme.NAVY);

    }


    // =========================================================
    // LOAD SAMPLE DATA
    // =========================================================

    private void loadSampleData() {

        stopEditing();

        int targetProcesses;
        int targetResources;

        try {
            processSpinner.commitEdit();
        } catch (Exception ignored) {
        }

        try {
            resourceSpinner.commitEdit();
        } catch (Exception ignored) {
        }

        Object rawProcesses = processSpinner.getValue();
        Object rawResources = resourceSpinner.getValue();

        if (rawProcesses == null || rawProcesses.toString().trim().isEmpty()) {
            targetProcesses = 5;
        } else {
            int parsed = Integer.parseInt(rawProcesses.toString().trim());
            targetProcesses = (parsed <= 0) ? 5 : Math.min(parsed, MAX_ITEMS);
        }

        if (rawResources == null || rawResources.toString().trim().isEmpty()) {
            targetResources = 3;
        } else {
            int parsed = Integer.parseInt(rawResources.toString().trim());
            targetResources = (parsed <= 0) ? 3 : Math.min(parsed, MAX_ITEMS);
        }

        totalModel = null;
        allocationModel = null;
        maximumModel = null;

        processSpinner.setValue(targetProcesses);
        resourceSpinner.setValue(targetResources);

        resizeTables(targetProcesses, targetResources);

        Random random = new Random();

        int[] sampleAllocationSum = new int[targetResources];
        int[][] sampleAllocation = new int[targetProcesses][targetResources];
        int[][] sampleMaximum = new int[targetProcesses][targetResources];
        int[] sampleTotal = new int[targetResources];

        for (int i = 0; i < targetProcesses; i++) {
            for (int j = 0; j < targetResources; j++) {
                int maxVal = random.nextInt(7) + 2; // 2..8
                int allocVal = random.nextInt(maxVal + 1); // 0..maxVal so Allocation <= Maximum
                sampleMaximum[i][j] = maxVal;
                sampleAllocation[i][j] = allocVal;
                sampleAllocationSum[j] += allocVal;
            }
        }

        for (int j = 0; j < targetResources; j++) {
            int maxAcrossProcesses = 0;
            for (int i = 0; i < targetProcesses; i++) {
                if (sampleMaximum[i][j] > maxAcrossProcesses) {
                    maxAcrossProcesses = sampleMaximum[i][j];
                }
            }
            int extraAvailable = random.nextInt(4) + 1; // 1..4 initial available units
            sampleTotal[j] = Math.max(maxAcrossProcesses, sampleAllocationSum[j] + extraAvailable);
        }

        for (int j = 0; j < resourceCount; j++) {
            totalModel.setValueAt(sampleTotal[j], 0, j + 1);
        }

        for (int i = 0; i < processCount; i++) {
            for (int j = 0; j < resourceCount; j++) {
                allocationModel.setValueAt(sampleAllocation[i][j], i, j + 1);
                maximumModel.setValueAt(sampleMaximum[i][j], i, j + 1);
            }
        }

        initialOutput.setText("Run the simulation to view results.");
        resultOutput.setText("Run the simulation to view results.");
        formulaOutput.setText("Run the simulation to view results.");
        simulationLog.setText("Run the simulation to view results.");
        workProgressModel.setRowCount(0);

        statusLabel.setText("  SAMPLE DATA LOADED  ");
        statusLabel.setBackground(Theme.LIGHT_BLUE);
        statusLabel.setForeground(Theme.BLUE);

    }
    // =========================================================
    // ERROR MESSAGE
    // =========================================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
        );

    }

}
