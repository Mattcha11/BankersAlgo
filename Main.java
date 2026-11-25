import javax.swing.SwingUtilities;

/**
 * Entry point of the Banker's Algorithm simulator.
 */
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            BankersFrame application = new BankersFrame();

            application.setVisible(true);

        });

    }

}
