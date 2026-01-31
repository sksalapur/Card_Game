package com.myteam.memory.controller;

import com.myteam.memory.model.Card;
import com.myteam.memory.model.GameModel;
import com.myteam.memory.util.HighScoreStore;
import com.myteam.memory.util.ResourceLoader;
import com.myteam.memory.view.GamePanel;
import com.myteam.memory.view.MainWindow;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Coordinates user input from the game view to the model.
 */
public class GameController implements PropertyChangeListener {
    private final GameModel model;
    private final MainWindow mainWindow;
    private final ResourceLoader resourceLoader;
    private final HighScoreStore highScoreStore;
    private GamePanel gamePanel;
    private int lastRows = 4;
    private int lastCols = 4;
    private String lastTheme = "theme1";

    /**
     * Constructs a controller.
     */
    public GameController(final GameModel model, final MainWindow mainWindow,
                          final ResourceLoader resourceLoader, final HighScoreStore highScoreStore) {
        this.model = model;
        this.mainWindow = mainWindow;
        this.resourceLoader = resourceLoader;
        this.highScoreStore = highScoreStore;
        this.model.addListener(this);
    }

    /**
     * Starts a new game with given options.
     */
    public void startNewGame(final int rows, final int cols, final String theme) {
        this.lastRows = rows;
        this.lastCols = cols;
        this.lastTheme = theme;
        model.startGame(rows, cols, theme);
        gamePanel = mainWindow.showGamePanel(rows, cols, resourceLoader);
        gamePanel.bindController(this);
        refreshBoard();
        refreshStatus();
    }

    /**
     * Handle a card click from the UI.
     */
    public void onCardClicked(final int row, final int col) {
        model.flipCard(row, col);
    }

    /**
     * Pauses the game.
     */
    public void pauseGame() {
        model.pauseGame();
        if (gamePanel != null) {
            gamePanel.setPaused(true);
        }
    }

    /**
     * Resumes the game.
     */
    public void resumeGame() {
        model.resumeGame();
        if (gamePanel != null) {
            gamePanel.setPaused(false);
        }
    }

    /**
     * Restarts using last configuration.
     */
    public void restartGame() {
        startNewGame(lastRows, lastCols, lastTheme);
    }

    /**
     * Refreshes the visual board from the model snapshot.
     */
    private void refreshBoard() {
        if (gamePanel == null) {
            return;
        }
        Card[] snapshot = model.getGridSnapshot();
        gamePanel.render(snapshot);
    }

    /**
     * Updates status bar with moves/time/score.
     */
    public void refreshStatus() {
        if (gamePanel == null) {
            return;
        }
        Map<String, Object> status = model.snapshotStatus();
        Duration elapsed = (Duration) status.get("elapsed");
        gamePanel.updateStatus((Integer) status.get("moves"),
                (Integer) status.get("score"),
                elapsed);
    }

    @Override
    public void propertyChange(final PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case GameModel.EVENT_STATE_RESET -> SwingUtilities.invokeLater(this::refreshBoard);
            case GameModel.EVENT_CARD_UPDATED -> SwingUtilities.invokeLater(this::refreshBoard);
            case GameModel.EVENT_SCORE_UPDATED -> SwingUtilities.invokeLater(this::refreshStatus);
            case GameModel.EVENT_GAME_WON -> SwingUtilities.invokeLater(this::handleWin);
            default -> {
                // no-op
            }
        }
    }

    private void handleWin() {
        refreshBoard();
        refreshStatus();
        String name = JOptionPane.showInputDialog(mainWindow,
                "You won! Enter your name for the high score table:",
                "Victory", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.isBlank()) {
            highScoreStore.addScore(name, model.getRows(), model.getCols(),
                    model.getMoveCount(), model.getElapsedTime(), model.getScore());
        }
        List<HighScoreStore.ScoreEntry> scores = highScoreStore.readScores();
        gamePanel.showHighScores(scores);
    }
}

