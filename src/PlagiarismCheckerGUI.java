import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Swing GUI for the Plagiarism Checker (OS2 Project #6).
 *
 * Input : directory (text field / Browse), similarity threshold, number of threads.
 * Output: colored N x N similarity matrix, table of suspicious pairs (sorted),
 *         progress bar, per-thread status, total execution time.
 *
 * All methods called by worker threads (initProgressBar, updateThreadStatus,
 * onPairCompared) are thread-safe: they only hand work to the Event Dispatch Thread.
 */
public class PlagiarismCheckerGUI extends JFrame {

    // ---- input widgets
    private final JTextField pathField = new JTextField(32);
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(70.0, 0.0, 100.0, 1.0));
    private final JSpinner threadsSpinner = new JSpinner(
            new SpinnerNumberModel(Runtime.getRuntime().availableProcessors(), 1, 64, 1));
    private final JButton browseButton = new JButton("Browse...");
    private final JButton startButton = new JButton("Start Analysis");

    // ---- output widgets
    private final DefaultListModel<String> submissionListModel = new DefaultListModel<>();
    private final MatrixPanel matrixPanel = new MatrixPanel();
    private final DefaultTableModel suspiciousModel = new DefaultTableModel(
            new Object[]{"#", "Team A", "Team B", "Similarity"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JProgressBar progressBar = new JProgressBar(0, 1);
    private final JLabel phaseLabel = new JLabel("Phase: idle");
    private final JLabel timeLabel = new JLabel("Total execution time: 0.000 s");
    private final JPanel threadPanel = new JPanel(new GridLayout(0, 2, 8, 2));
    private final List<JLabel> threadLabels = new ArrayList<>();
    private final JLabel submissionsTitle = new JLabel("0 found");

    private final javax.swing.Timer clock;
    private volatile long startNanos;

    public PlagiarismCheckerGUI(String initialDir) {
        super("Plagiarism Checker - OS2 Project #6");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(6, 6));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        pathField.setText(initialDir);
        add(buildControlPanel(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusPanel(), BorderLayout.SOUTH);

        clock = new javax.swing.Timer(50, e -> showElapsed());

        browseButton.addActionListener(e -> browse());
        startButton.addActionListener(e -> startAnalysis());

        setSize(1150, 760);
        setLocationRelativeTo(null);

        if (!initialDir.isEmpty()) {
            identifySubmissions(initialDir);
        }
    }

    // =====================================================================
    // Layout
    // =====================================================================

    private JComponent buildControlPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBorder(BorderFactory.createTitledBorder("Input"));
        p.add(new JLabel("Directory:"));
        p.add(pathField);
        p.add(browseButton);
        p.add(new JLabel("Threshold (%):"));
        p.add(thresholdSpinner);
        p.add(new JLabel("Threads:"));
        p.add(threadsSpinner);
        p.add(startButton);
        return p;
    }

    private JComponent buildCenter() {
        // left: submissions identified by the main thread
        JList<String> list = new JList<>(submissionListModel);
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Submissions"));
        submissionsTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
        left.add(submissionsTitle, BorderLayout.NORTH);
        left.add(new JScrollPane(list), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(170, 100));

        // middle: similarity matrix
        JScrollPane matrixScroll = new JScrollPane(matrixPanel);
        matrixScroll.setBorder(BorderFactory.createTitledBorder("Similarity matrix (N x N)"));

        // right: suspicious pairs
        JTable table = new JTable(suspiciousModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(right);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Suspicious pairs (sorted by similarity)"));
        tableScroll.setPreferredSize(new Dimension(340, 100));

        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.add(left, BorderLayout.WEST);
        center.add(matrixScroll, BorderLayout.CENTER);
        center.add(tableScroll, BorderLayout.EAST);
        return center;
    }

    private JComponent buildStatusPanel() {
        progressBar.setStringPainted(true);
        progressBar.setString("0 / 0 pairs");

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(phaseLabel, BorderLayout.WEST);
        top.add(progressBar, BorderLayout.CENTER);
        top.add(timeLabel, BorderLayout.EAST);

        JScrollPane threads = new JScrollPane(threadPanel);
        threads.setBorder(BorderFactory.createTitledBorder("Current work of each thread"));
        threads.setPreferredSize(new Dimension(100, 120));

        JPanel p = new JPanel(new BorderLayout(4, 6));
        p.add(top, BorderLayout.NORTH);
        p.add(threads, BorderLayout.CENTER);
        return p;
    }

    // =====================================================================
    // User actions (run on the Event Dispatch Thread)
    // =====================================================================

    private void browse() {
        JFileChooser chooser = new JFileChooser(pathField.getText().isEmpty() ? "." : pathField.getText());
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select the directory containing the team submissions");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String dir = chooser.getSelectedFile().getAbsolutePath();
            pathField.setText(dir);
            identifySubmissions(dir);
        }
    }

    /** Main-thread job of the problem model: identify submissions and show them. */
    private List<Submission> identifySubmissions(String dir) {
        try {
            List<Submission> subs = new SubmissionsLoader().loadSubmissions(dir);
            showSubmissions(subs);
            phaseLabel.setText("Phase: " + subs.size() + " submissions found");
            return subs;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot read directory:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void startAnalysis() {
        final String dir = pathField.getText().trim();
        if (dir.isEmpty() || !new File(dir).isDirectory()) {
            JOptionPane.showMessageDialog(this, "Please choose a valid directory first.",
                    "Input needed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final double threshold = ((Number) thresholdSpinner.getValue()).doubleValue();
        final int threads = ((Number) threadsSpinner.getValue()).intValue();

        List<Submission> subs = identifySubmissions(dir);
        if (subs == null) return;
        if (subs.size() < 2) {
            JOptionPane.showMessageDialog(this, "Need at least 2 submissions (found " + subs.size() + ").",
                    "Input needed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setInputsEnabled(false);
        buildThreadPanel(threads);
        suspiciousModel.setRowCount(0);
        progressBar.setMaximum(1);
        progressBar.setValue(0);
        progressBar.setString("0 / 0 pairs");

        startNanos = System.nanoTime();
        clock.start();

        // Controller thread: the Swing thread must never block on the two phases.
        new Thread(() -> runAnalysis(subs, threads, threshold), "Controller").start();
    }

    // =====================================================================
    // The two phases (run on the controller thread)
    // =====================================================================

    private void runAnalysis(List<Submission> subs, int threads, double threshold) {
        try {
            // ---------------- Phase 1: preparation (barrier inside prepareAll)
            setPhase("Phase 1: preparing submissions");
            PreparationManager preparation = new PreparationManager(subs, threads, this::updateThreadStatus);
            preparation.prepareAll();
            // Idle the unused preparation threads' labels so the panel stays accurate
            for (int t = preparation.getNumThreads() + 1; t <= threads; t++) {
                updateThreadStatus(t, "Idle (not needed for preparation)");
            }

            // ---------------- Phase 2: comparison (starts only after ALL are prepared)
            setPhase("Phase 2: comparing pairs");
            ComparisonManager comparison = new ComparisonManager(subs, threads, threshold,
                    new SimilarityCalculator(), this);
            comparison.compareAll();

            setPhase("Done");
        } catch (Throwable t) {
            t.printStackTrace();
            setPhase("Failed: " + t);
        } finally {
            final long elapsed = System.nanoTime() - startNanos;
            SwingUtilities.invokeLater(() -> {
                clock.stop();
                timeLabel.setText(String.format(Locale.US, "Total execution time: %.3f s", elapsed / 1e9));
                setInputsEnabled(true);
            });
        }
    }

    // =====================================================================
    // Callbacks used by ComparisonManager / PreparationManager (any thread)
    // =====================================================================

    public void initProgressBar(int totalPairs) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setMaximum(Math.max(1, totalPairs));
            progressBar.setValue(0);
            progressBar.setString("0 / " + totalPairs + " pairs");
        });
    }

    public void updateThreadStatus(int threadId, String text) {
        SwingUtilities.invokeLater(() -> {
            if (threadId >= 1 && threadId <= threadLabels.size()) {
                threadLabels.get(threadId - 1).setText("Thread " + threadId + ": " + text);
            }
        });
    }

    public void onPairCompared(int i, int j, double similarity, int done, List<ComparisonPair> suspiciousSnapshot) {
        SwingUtilities.invokeLater(() -> {
            matrixPanel.setCell(i, j, similarity);
            progressBar.setValue(done);
            progressBar.setString(done + " / " + progressBar.getMaximum() + " pairs");

            // Refresh table only if the suspicious list changed
            if (suspiciousSnapshot.size() != suspiciousModel.getRowCount() || similarity >= matrixPanel.threshold) {
                suspiciousModel.setRowCount(0);
                int rank = 1;
                for (ComparisonPair p : suspiciousSnapshot) {
                    suspiciousModel.addRow(new Object[]{rank++, p.subA.getTeamName(), p.subB.getTeamName(),
                            String.format(Locale.US, "%.2f %%", p.similarity)});
                }
            }
        });
    }

    // =====================================================================
    // Helpers (EDT)
    // =====================================================================

    private void setPhase(String text) {
        SwingUtilities.invokeLater(() -> phaseLabel.setText(text));
    }

    private void showElapsed() {
        double s = (System.nanoTime() - startNanos) / 1e9;
        timeLabel.setText(String.format(Locale.US, "Total execution time: %.3f s", s));
    }

    private void setInputsEnabled(boolean on) {
        startButton.setEnabled(on);
        browseButton.setEnabled(on);
        pathField.setEnabled(on);
        thresholdSpinner.setEnabled(on);
        threadsSpinner.setEnabled(on);
    }

    private void showSubmissions(List<Submission> subs) {
        submissionListModel.clear();
        List<String> names = new ArrayList<>();
        for (int i = 0; i < subs.size(); i++) {
            names.add(subs.get(i).getTeamName());
            submissionListModel.addElement((i + 1) + ". " + subs.get(i).getTeamName());
        }
        submissionsTitle.setText(subs.size() + " found");
        matrixPanel.reset(names, ((Number) thresholdSpinner.getValue()).doubleValue());
    }

    private void buildThreadPanel(int threads) {
        threadPanel.removeAll();
        threadLabels.clear();
        for (int t = 1; t <= threads; t++) {
            JLabel l = new JLabel("Thread " + t + ": Idle");
            threadLabels.add(l);
            threadPanel.add(l);
        }
        threadPanel.revalidate();
        threadPanel.repaint();
    }

    // =====================================================================
    // Colored N x N grid
    // =====================================================================

    private static class MatrixPanel extends JPanel {
        private static final int LABEL_W = 110;
        private static final int HEADER_H = 26;
        private static final int MIN_CELL = 38;

        private List<String> names = new ArrayList<>();
        private double[][] values = new double[0][0]; // NaN = not compared yet
        volatile double threshold = 70.0;

        MatrixPanel() {
            setBackground(Color.WHITE);
            ToolTipManager.sharedInstance().registerComponent(this);
        }

        void reset(List<String> teamNames, double thr) {
            names = new ArrayList<>(teamNames);
            threshold = thr;
            int n = names.size();
            values = new double[n][n];
            for (double[] row : values) java.util.Arrays.fill(row, Double.NaN);
            for (int i = 0; i < n; i++) values[i][i] = 100.0;
            revalidate();
            repaint();
        }

        void setCell(int i, int j, double v) {
            if (i < values.length && j < values.length) {
                values[i][j] = v;
                values[j][i] = v;
                repaint();
            }
        }

        private int cellSize() {
            int n = Math.max(1, names.size());
            int avail = Math.min(getWidth() - LABEL_W - 4, getHeight() - HEADER_H - 4);
            return Math.max(MIN_CELL, Math.min(70, avail / n));
        }

        @Override
        public Dimension getPreferredSize() {
            int n = names.size();
            return new Dimension(LABEL_W + n * MIN_CELL + 6, HEADER_H + n * MIN_CELL + 6);
        }

        /** Green (0 %) -> yellow -> red (100 %). */
        static Color colorFor(double pct) {
            float t = (float) Math.max(0, Math.min(100, pct)) / 100f;
            float hue = (1f - t) * 0.33f;
            return Color.getHSBColor(hue, 0.65f, 0.97f);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int n = names.size();
            if (n == 0) {
                g.setColor(Color.GRAY);
                g.drawString("Choose a directory to see the submissions.", 16, 28);
                g.dispose();
                return;
            }
            int cs = cellSize();
            Font base = g.getFont();
            FontMetrics fm = g.getFontMetrics();

            for (int c = 0; c < n; c++) {
                String s = String.valueOf(c + 1);
                g.setColor(Color.DARK_GRAY);
                g.drawString(s, LABEL_W + c * cs + (cs - fm.stringWidth(s)) / 2, HEADER_H - 8);
            }
            for (int r = 0; r < n; r++) {
                String label = (r + 1) + ". " + names.get(r);
                while (fm.stringWidth(label) > LABEL_W - 8 && label.length() > 4) {
                    label = label.substring(0, label.length() - 2);
                }
                g.setColor(Color.DARK_GRAY);
                g.drawString(label, 4, HEADER_H + r * cs + (cs + fm.getAscent()) / 2 - 2);

                for (int c = 0; c < n; c++) {
                    int x = LABEL_W + c * cs, y = HEADER_H + r * cs;
                    double v = values[r][c];
                    if (r == c) {
                        g.setColor(new Color(0x9AA3AE));
                    } else if (Double.isNaN(v)) {
                        g.setColor(new Color(0xEDEDED));
                    } else {
                        g.setColor(colorFor(v));
                    }
                    g.fillRect(x, y, cs, cs);
                    g.setColor(Color.WHITE);
                    g.drawRect(x, y, cs, cs);

                    if (r != c && !Double.isNaN(v)) {
                        if (v >= threshold) { // suspicious: dark outline
                            g.setColor(new Color(0x7A0000));
                            g.setStroke(new BasicStroke(2.5f));
                            g.drawRect(x + 1, y + 1, cs - 2, cs - 2);
                            g.setStroke(new BasicStroke(1f));
                        }
                        if (cs >= 34) {
                            g.setFont(base.deriveFont(Font.PLAIN, 11f));
                            String t = String.format(Locale.US, "%.0f", v);
                            g.setColor(Color.BLACK);
                            g.drawString(t, x + (cs - g.getFontMetrics().stringWidth(t)) / 2, y + cs / 2 + 4);
                            g.setFont(base);
                        }
                    }
                }
            }
            g.dispose();
        }

        @Override
        public String getToolTipText(java.awt.event.MouseEvent e) {
            int n = names.size();
            if (n == 0) return null;
            int cs = cellSize();
            int c = (e.getX() - LABEL_W) / cs, r = (e.getY() - HEADER_H) / cs;
            if (e.getX() < LABEL_W || e.getY() < HEADER_H || r < 0 || c < 0 || r >= n || c >= n) return null;
            double v = values[r][c];
            String pct = Double.isNaN(v) ? "not compared yet" : String.format(Locale.US, "%.2f %%", v);
            return names.get(r) + " vs " + names.get(c) + ": " + pct;
        }
    }
}
