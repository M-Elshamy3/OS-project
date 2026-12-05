import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class PlagiarismGUI extends JFrame {

    private JTextField pathField;
    private JSpinner thresholdSpinner, threadsSpinner;
    private JButton browseButton, startButton;
    private JTable matrixTable;
    private DefaultTableModel matrixModel, suspiciousModel;
    private JProgressBar progressBar;
    private JLabel timeLabel;
    private JPanel threadStatusPanel;
    private List<JLabel> threadLabels;

    private List<Submission> submissions;
    private double[][] similarityMatrix;
    private double threshold;
    private int totalPairs, comparedPairs;
    private boolean[][] compared;

    private int lastThreads = -1;
    private long lastTimeMs = -1;

    private final Color COLOR_NOT_COMPARED = new Color(220, 220, 220);
    private final Color COLOR_DIAGONAL = new Color(100, 100, 255);

    public PlagiarismGUI() {
        super("Plagiarism Checker - Project #6");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Input"));

        panel.add(new JLabel("Directory:"));
        pathField = new JTextField(28);
        panel.add(pathField);

        browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> browseDirectory());
        panel.add(browseButton);

        panel.add(new JLabel("   Threshold (%):"));
        thresholdSpinner = new JSpinner(new SpinnerNumberModel(70, 0, 100, 5));
        panel.add(thresholdSpinner);

        int defaultThreads = Runtime.getRuntime().availableProcessors();
        panel.add(new JLabel("   Threads:"));
        threadsSpinner = new JSpinner(new SpinnerNumberModel(defaultThreads, 1, 64, 1));
        panel.add(threadsSpinner);

        startButton = new JButton("Start");
        startButton.addActionListener(e -> startCheck());
        panel.add(startButton);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2, 6, 0));
        center.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        matrixModel = new DefaultTableModel();
        matrixTable = new JTable(matrixModel) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        matrixTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        matrixTable.setRowHeight(28);
        matrixTable.setDefaultRenderer(Object.class, new MatrixCellRenderer());
        JScrollPane matrixScroll = new JScrollPane(matrixTable);
        matrixScroll.setBorder(BorderFactory.createTitledBorder("Similarity Matrix"));
        center.add(matrixScroll);

        suspiciousModel = new DefaultTableModel(new String[]{"Team A", "Team B", "Similarity (%)"}, 0);
        JTable suspiciousTable = new JTable(suspiciousModel) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JScrollPane suspScroll = new JScrollPane(suspiciousTable);
        suspScroll.setBorder(BorderFactory.createTitledBorder("Suspicious Pairs (above threshold)"));
        center.add(suspScroll);

        return center;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setBorder(BorderFactory.createEmptyBorder(2, 6, 6, 6));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("0 / 0 pairs");
        bottom.add(progressBar, BorderLayout.NORTH);

        threadStatusPanel = new JPanel();
        threadStatusPanel.setLayout(new BoxLayout(threadStatusPanel, BoxLayout.Y_AXIS));
        threadStatusPanel.setBorder(BorderFactory.createTitledBorder("Thread Activity"));
        JScrollPane threadScroll = new JScrollPane(threadStatusPanel);
        threadScroll.setPreferredSize(new Dimension(0, 90));
        bottom.add(threadScroll, BorderLayout.CENTER);

        timeLabel = new JLabel("Execution time: -");
        timeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        timeLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 0));
        bottom.add(timeLabel, BorderLayout.SOUTH);

        return bottom;
    }

    private void browseDirectory() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Submissions Directory");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            pathField.setText(chooser.getSelectedFile().getAbsolutePath());
    }

    private void startCheck() {
        String dirPath = pathField.getText().trim();
        if (dirPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a submissions directory.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        threshold = (int) thresholdSpinner.getValue();
        int numThreads = (int) threadsSpinner.getValue();
        startButton.setEnabled(false);

        suspiciousModel.setRowCount(0);
        threadStatusPanel.removeAll();
        threadStatusPanel.revalidate();
        progressBar.setValue(0);
        progressBar.setString("Loading...");
        timeLabel.setText("Execution time: running...");

        new Thread(() -> {
            try {
                SubmissionManager manager = new SubmissionManager();
                submissions = manager.loadSubmissions(dirPath);
                int n = submissions.size();
                totalPairs = n * (n - 1) / 2;
                comparedPairs = 0;
                compared = new boolean[n][n];

                SwingUtilities.invokeAndWait(() -> setupMatrixTable(n));
                SwingUtilities.invokeAndWait(() -> setupThreadLabels(numThreads));

                ThreadManager tm = new ThreadManager(submissions, numThreads, threshold,
                        new ThreadManager.ProgressListener() {

                    public void onSubmissionPrepared(int index, String teamName) {
                        SwingUtilities.invokeLater(() ->
                            progressBar.setString("Prepared: " + teamName));
                    }

                    public void onComparisonDone(int a, int b, double sim) {
                        SwingUtilities.invokeLater(() -> {
                            comparedPairs++;
                            compared[a][b] = true;
                            compared[b][a] = true;

                            matrixModel.setValueAt(String.format("%.1f", sim), a, b + 1);
                            matrixModel.setValueAt(String.format("%.1f", sim), b, a + 1);

                            int pct = (int) (comparedPairs * 100.0 / totalPairs);
                            progressBar.setValue(pct);
                            progressBar.setString(comparedPairs + " / " + totalPairs + " pairs");

                            if (sim >= threshold) addSuspiciousPair(
                                submissions.get(a).getTeamName(),
                                submissions.get(b).getTeamName(), sim);

                            matrixTable.repaint();
                        });
                    }

                    public void onThreadStatus(int threadId, String status) {
                        SwingUtilities.invokeLater(() -> {
                            if (threadId >= 1 && threadId <= threadLabels.size())
                                threadLabels.get(threadId - 1).setText("Thread " + threadId + ": " + status);
                        });
                    }

                    public void onPhaseComplete(int phase) {
                        SwingUtilities.invokeLater(() -> {
                            if (phase == 1)
                                progressBar.setString("Phase 1 done - starting comparisons...");
                        });
                    }

                    public void onAllComplete(long executionTimeMs) {
                        SwingUtilities.invokeLater(() -> {
                            double seconds = executionTimeMs / 1000.0;
                            double throughput = totalPairs > 0 && executionTimeMs > 0 ? (totalPairs * 1000.0 / executionTimeMs) : 0;
                            String speedup = "";
                            if (lastThreads > 0 && lastThreads != numThreads && lastTimeMs > 0 && executionTimeMs > 0) {
                                double factor = (double) lastTimeMs / executionTimeMs;
                                speedup = String.format(" | vs %d threads: %.1fx %s", lastThreads, factor, factor >= 1.0 ? "faster" : "slower");
                            }
                            lastThreads = numThreads;
                            lastTimeMs = executionTimeMs;

                            timeLabel.setText(String.format("Execution time: %.2f s (%d ms) | Threads: %d | Throughput: %.0f pairs/s%s",
                                    seconds, executionTimeMs, numThreads, throughput, speedup));
                            progressBar.setValue(100);
                            progressBar.setString("Done! " + comparedPairs + " / " + totalPairs + " pairs");
                            startButton.setEnabled(true);
                        });
                    }
                });

                similarityMatrix = tm.getSimilarityMatrix();
                tm.start();

            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Loading Submissions", JOptionPane.ERROR_MESSAGE);
                    startButton.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, ex.toString(), "Error", JOptionPane.ERROR_MESSAGE);
                    startButton.setEnabled(true);
                });
            }
        }, "LoaderThread").start();
    }

    private void setupMatrixTable(int n) {
        matrixModel.setRowCount(0);
        matrixModel.setColumnCount(0);

        Vector<String> colNames = new Vector<>();
        colNames.add("");
        for (Submission s : submissions) colNames.add(s.getTeamName());
        matrixModel.setColumnIdentifiers(colNames);

        for (int i = 0; i < n; i++) {
            Vector<String> row = new Vector<>();
            row.add(submissions.get(i).getTeamName());
            for (int j = 0; j < n; j++) row.add(i == j ? "100.0" : "-");
            matrixModel.addRow(row);
        }

        for (int c = 0; c < matrixTable.getColumnCount(); c++)
            matrixTable.getColumnModel().getColumn(c).setPreferredWidth(c == 0 ? 80 : 55);
    }

    private void setupThreadLabels(int numThreads) {
        threadStatusPanel.removeAll();
        threadLabels = new ArrayList<>();
        for (int i = 1; i <= numThreads; i++) {
            JLabel label = new JLabel("Thread " + i + ": Idle");
            label.setFont(new Font("Monospaced", Font.PLAIN, 12));
            threadLabels.add(label);
            threadStatusPanel.add(label);
        }
        threadStatusPanel.revalidate();
        threadStatusPanel.repaint();
    }

    private void addSuspiciousPair(String teamA, String teamB, double sim) {
        String simStr = String.format("%.2f", sim);
        int insertAt = 0;
        for (int r = 0; r < suspiciousModel.getRowCount(); r++) {
            double existing = Double.parseDouble((String) suspiciousModel.getValueAt(r, 2));
            if (sim > existing) break;
            insertAt = r + 1;
        }
        suspiciousModel.insertRow(insertAt, new Object[]{teamA, teamB, simStr});
    }

    private class MatrixCellRenderer extends DefaultTableCellRenderer {

        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            cell.setHorizontalAlignment(SwingConstants.CENTER);

            if (col == 0) {
                cell.setBackground(new Color(230, 230, 230));
                cell.setForeground(Color.BLACK);
                cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                return cell;
            }

            int matrixCol = col - 1;

            if (row == matrixCol) {
                cell.setBackground(COLOR_DIAGONAL);
                cell.setForeground(Color.WHITE);
                return cell;
            }

            if (compared == null || !compared[row][matrixCol]) {
                cell.setBackground(COLOR_NOT_COMPARED);
                cell.setForeground(Color.GRAY);
                return cell;
            }

            double sim = similarityMatrix[row][matrixCol];
            cell.setBackground(getColorForSimilarity(sim));
            cell.setForeground(sim > 60 ? Color.WHITE : Color.BLACK);
            return cell;
        }

        private Color getColorForSimilarity(double sim) {
            float ratio = (float) (sim / 100.0);
            int r, g;
            if (ratio < 0.5f) {
                r = (int) (255 * (ratio * 2));
                g = 200;
            } else {
                r = 255;
                g = (int) (200 * (1 - (ratio - 0.5f) * 2));
            }
            return new Color(Math.min(255, Math.max(0, r)), Math.min(255, Math.max(0, g)), 50);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new PlagiarismGUI().setVisible(true);
        });
    }
}
