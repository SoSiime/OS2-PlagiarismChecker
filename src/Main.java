import javax.swing.SwingUtilities;

/**
 * Entry point. The main thread only starts the GUI; the GUI identifies the
 * submissions, then runs Phase 1 (preparation) and Phase 2 (comparison) on worker threads.
 * Optional argument: a directory to pre-fill in the GUI.
 */
public class Main {
    public static void main(String[] args) {
        final String initialDir = args.length > 0 ? args[0] : "";
        SwingUtilities.invokeLater(() -> new PlagiarismCheckerGUI(initialDir).setVisible(true));
    }
}
