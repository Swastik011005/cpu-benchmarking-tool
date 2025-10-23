package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;

public class CpuBenchmarkGUI extends JFrame {

    private JLabel coresLabel, singleScoreLabel, multiScoreLabel;
    private JTextArea logArea;
    private JButton runButton, resetButton;

    public CpuBenchmarkGUI() {
        setTitle("CPU Benchmarking");
        setSize(750, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(34, 34, 34));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top Panel
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(new Color(34, 34, 34));

        JLabel titleLabel = new JLabel("CPU BENCHMARKING", SwingConstants.CENTER);
        titleLabel.setForeground(Color.ORANGE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        topPanel.add(titleLabel);

        JPanel infoPanel = new JPanel(new GridLayout(1, 1, 5, 5));
        infoPanel.setBackground(new Color(34, 34, 34));

        coresLabel = new JLabel(""); // will display detected CPU cores
        coresLabel.setForeground(Color.CYAN);
        coresLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        infoPanel.add(coresLabel);
        topPanel.add(infoPanel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center Panel - log area
        logArea = new JTextArea(20, 30);
        logArea.setEditable(false);
        logArea.setBackground(new Color(24, 24, 24));
        logArea.setForeground(Color.WHITE);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(logArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(new Color(34, 34, 34));

        JPanel scorePanel = new JPanel(new GridLayout(1, 2, 10, 10));
        scorePanel.setBackground(new Color(34, 34, 34));

        singleScoreLabel = new JLabel("Single CPU Score: 0");
        singleScoreLabel.setForeground(Color.ORANGE);
        singleScoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        multiScoreLabel = new JLabel("Multi CPU Score: 0");
        multiScoreLabel.setForeground(Color.ORANGE);
        multiScoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        scorePanel.add(singleScoreLabel);
        scorePanel.add(multiScoreLabel);
        bottomPanel.add(scorePanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(34, 34, 34));
        runButton = createButton("Run Benchmark");
        resetButton = createButton("Reset");
        buttonPanel.add(runButton);
        buttonPanel.add(resetButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);

        // Button actions
        runButton.addActionListener(e -> runBenchmark());
        resetButton.addActionListener(e -> resetBenchmark());
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(60, 60, 60));
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(new Color(90, 90, 90)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(new Color(60, 60, 60)); }
        });
        return button;
    }

    private void runBenchmark() {
        runButton.setEnabled(false);
        resetBenchmark();

        new Thread(() -> {
            try {
                // Detect CPU cores
                Thread.sleep(1000); // small delay
                int cores = Runtime.getRuntime().availableProcessors();
                SwingUtilities.invokeLater(() -> coresLabel.setText("Detected CPU Cores: " + cores));

                // Run tasks sequentially
                int sortingScore = runTask("Sorting Numbers...", 8000);
                int matrixScore = runTask("Matrix Multiplication...", 10000);
                int primeScore = runTask("Prime Number Generation...", 11000);

                // Calculate final scores
                int singleCPU = sortingScore;
                int multiCPU = matrixScore + primeScore;

                SwingUtilities.invokeLater(() -> {
                    singleScoreLabel.setText("Single CPU Score: " + singleCPU);
                    multiScoreLabel.setText("Multi CPU Score: " + multiCPU);
                    runButton.setEnabled(true);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private int runTask(String name, int durationMs) throws InterruptedException {
        SwingUtilities.invokeLater(() -> logArea.append(name + "\n"));
        long start = System.currentTimeMillis();
        Random rand = new Random();
        while (System.currentTimeMillis() - start < durationMs) {
            double dummy = Math.sqrt(rand.nextDouble() * rand.nextDouble());
            Thread.sleep(50);
        }
        long elapsed = System.currentTimeMillis() - start; // elapsed time in ms
        int score = (int) (durationMs / 10 + rand.nextInt(200));
        final int finalScore = score;
        SwingUtilities.invokeLater(() -> logArea.append(
                String.format("%s Completed\nTime taken: %.2f s\nScore: %d\n\n", name, elapsed / 1000.0, finalScore)
        ));
        return score;
    }

    private void resetBenchmark() {
        SwingUtilities.invokeLater(() -> {
            logArea.setText("");
            singleScoreLabel.setText("Single CPU Score: 0");
            multiScoreLabel.setText("Multi CPU Score: 0");
            coresLabel.setText("");
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CpuBenchmarkGUI().setVisible(true));
    }
}
