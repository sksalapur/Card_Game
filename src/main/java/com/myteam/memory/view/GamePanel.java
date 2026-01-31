package com.myteam.memory.view;

import com.myteam.memory.controller.GameController;
import com.myteam.memory.model.Card;
import com.myteam.memory.util.HighScoreStore;
import com.myteam.memory.util.ResourceLoader;

import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;

/**
 * Game view rendering the grid of cards and status bar.
 */
public class GamePanel extends JPanel {
    private final int rows;
    private final int cols;
    private final ResourceLoader resourceLoader;
    private GameController controller;
    private final JToggleButton[][] buttons;
    private final JPanel gridPanel = new JPanel();
    private final JLabel statusLabel = new JLabel("Moves: 0 | Score: 0 | Time: 00:00");
    private final javax.swing.JButton pauseButton = new javax.swing.JButton("Pause");
    private final javax.swing.JButton restartButton = new javax.swing.JButton("Restart");
    private final Timer statusTimer;

    /**
     * Creates a new game panel.
     */
    public GamePanel(final int rows, final int cols, final ResourceLoader loader) {
        this.rows = rows;
        this.cols = cols;
        this.resourceLoader = loader;
        this.buttons = new JToggleButton[rows][cols];
        setLayout(new BorderLayout());
        JPanel topBar = new JPanel();
        pauseButton.addActionListener(e -> {
            if (controller == null) {
                return;
            }
            if (pauseButton.getText().equals("Pause")) {
                controller.pauseGame();
            } else {
                controller.resumeGame();
            }
        });
        restartButton.addActionListener(e -> {
            if (controller != null) {
                controller.restartGame();
            }
        });
        topBar.add(pauseButton);
        topBar.add(restartButton);
        add(topBar, BorderLayout.NORTH);
        gridPanel.setLayout(new GridLayout(rows, cols, 10, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildGrid();
        add(gridPanel, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Timer to refresh elapsed time every second
        statusTimer = new Timer(1000, e -> {
            if (controller != null) {
                controller.refreshStatus();
            }
        });
        statusTimer.start();
    }

    private void buildGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int row = r;
                int col = c;
                JToggleButton btn = new JToggleButton();
                btn.setFocusPainted(true);
                btn.setFocusable(true);
                btn.addActionListener(e -> {
                    if (controller != null) {
                        controller.onCardClicked(row, col);
                    }
                });
                installArrowNavigation(btn, row, col);
                buttons[r][c] = btn;
                gridPanel.add(btn);
            }
        }
    }

    /**
     * Ensures arrow keys move focus within the grid.
     */
    private void installArrowNavigation(final JToggleButton btn, final int row, final int col) {
        InputMap im = btn.getInputMap(JComponent.WHEN_FOCUSED);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "moveUp");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "moveDown");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "moveLeft");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "moveRight");
        btn.getActionMap().put("moveUp", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent e) {
                focusCell(Math.max(0, row - 1), col);
            }
        });
        btn.getActionMap().put("moveDown", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent e) {
                focusCell(Math.min(rows - 1, row + 1), col);
            }
        });
        btn.getActionMap().put("moveLeft", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent e) {
                focusCell(row, Math.max(0, col - 1));
            }
        });
        btn.getActionMap().put("moveRight", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent e) {
                focusCell(row, Math.min(cols - 1, col + 1));
            }
        });

        // Enter/Space flip
        btn.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(final KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    if (controller != null) {
                        controller.onCardClicked(row, col);
                    }
                }
            }
        });
    }

    private void focusCell(final int row, final int col) {
        buttons[row][col].requestFocusInWindow();
    }

    /**
     * Renders the provided card snapshot.
     */
    public void render(final Card[] cards) {
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (index >= cards.length) {
                    continue;
                }
                Card card = cards[index++];
                JToggleButton btn = buttons[r][c];
                btn.setSelected(card.isFaceUp());
                btn.setEnabled(!card.isMatched());
                int targetSize = Math.max(60, Math.min(getWidth(), getHeight()) / Math.max(rows, cols) - 20);
                if (card.isFaceUp() || card.isMatched()) {
                    btn.setIcon(resourceLoader.loadIcon(card.getIconKey(), targetSize));
                } else {
                    btn.setIcon(resourceLoader.getCardBack(targetSize));
                }
                btn.setBackground(card.isMatched() ? new Color(170, 255, 170) : Color.WHITE);
            }
        }
    }

    /**
     * Updates status bar.
     */
    public void updateStatus(final int moves, final int score, final Duration elapsed) {
        long minutes = elapsed.toMinutes();
        long seconds = elapsed.minusMinutes(minutes).toSeconds();
        statusLabel.setText(String.format("Moves: %d | Score: %d | Time: %02d:%02d", moves, score, minutes, seconds));
    }

    /**
     * Indicates paused state and toggles UI label.
     */
    public void setPaused(final boolean paused) {
        pauseButton.setText(paused ? "Resume" : "Pause");
        setInteractionEnabled(!paused);
    }

    private void setInteractionEnabled(final boolean enabled) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                buttons[r][c].setEnabled(enabled);
            }
        }
        restartButton.setEnabled(enabled);
    }

    /**
     * Displays high scores after a win.
     */
    public void showHighScores(final List<HighScoreStore.ScoreEntry> scores) {
        StringBuilder sb = new StringBuilder("High Scores:\n");
        for (HighScoreStore.ScoreEntry s : scores) {
            sb.append(String.format("%s - %s - %d moves - %ds - score %d%n",
                    s.player(), s.grid(), s.moves(), s.seconds(), s.score()));
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "High Scores", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Binds controller once created.
     */
    public void bindController(final GameController controller) {
        this.controller = controller;
    }
}

