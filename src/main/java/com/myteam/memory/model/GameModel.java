package com.myteam.memory.model;

import com.myteam.memory.util.ResourceLoader;

import javax.swing.Timer;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Core game logic handling card flips, matches, scoring, and timing.
 */
public class GameModel {
    public static final String EVENT_CARD_UPDATED = "cardUpdated";
    public static final String EVENT_STATE_RESET = "stateReset";
    public static final String EVENT_SCORE_UPDATED = "scoreUpdated";
    public static final String EVENT_GAME_WON = "gameWon";

    private final PropertyChangeSupport changeSupport = new PropertyChangeSupport(this);
    private final ResourceLoader resourceLoader;

    private int rows = 4;
    private int cols = 4;
    private String theme = "theme1";
    private int moveCount;
    private int matchesFound;
    private Card[] grid;
    private Instant startTime;
    private Instant pausedAt;
    private java.time.Duration pausedAccum = java.time.Duration.ZERO;
    private boolean paused;
    private boolean running;
    private int firstIndex = -1;
    private int secondIndex = -1;
    private Timer flipBackTimer;

    /**
     * Creates a new model.
     *
     * @param resourceLoader loader for icons
     */
    public GameModel(final ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * Starts a new game with the provided configuration.
     *
     * @param rows  number of rows
     * @param cols  number of columns
     * @param theme selected theme
     */
    public void startGame(final int rows, final int cols, final String theme) {
        if ((rows * cols) % 2 != 0) {
            throw new IllegalArgumentException("Grid must have an even number of cards");
        }
        this.rows = rows;
        this.cols = cols;
        this.theme = theme;
        this.moveCount = 0;
        this.matchesFound = 0;
        this.startTime = Instant.now();
        this.pausedAt = null;
        this.pausedAccum = java.time.Duration.ZERO;
        this.paused = false;
        this.running = true;
        this.firstIndex = -1;
        this.secondIndex = -1;
        Deck deck = new Deck(rows, cols, theme, resourceLoader);
        this.grid = deck.getCards().toArray(Card[]::new);
        changeSupport.firePropertyChange(EVENT_STATE_RESET, null, null);
        changeSupport.firePropertyChange(EVENT_SCORE_UPDATED, null, getScore());
    }

    /**
     * Attempts to flip a card at the given position.
     *
     * @param row row index
     * @param col column index
     */
    public void flipCard(final int row, final int col) {
        if (!running || paused || grid == null) {
            return;
        }
        int index = rowColToIndex(row, col);
        if (index < 0 || index >= grid.length) {
            return;
        }
        // Ignore interaction while two cards visible or card already revealed
        if (firstIndex != -1 && secondIndex != -1) {
            return;
        }
        Card card = grid[index];
        if (card.isMatched() || card.isFaceUp()) {
            return;
        }
        card.setFaceUp(true);
        changeSupport.firePropertyChange(EVENT_CARD_UPDATED, null, index);
        if (firstIndex == -1) {
            firstIndex = index;
            return;
        }
        if (secondIndex == -1 && index != firstIndex) {
            secondIndex = index;
            handleSelectionPair();
        }
    }

    private void handleSelectionPair() {
        moveCount++;
        Card first = grid[firstIndex];
        Card second = grid[secondIndex];
        if (first.getId() == second.getId()) {
            first.setMatched(true);
            second.setMatched(true);
            matchesFound++;
            resetSelection();
            changeSupport.firePropertyChange(EVENT_CARD_UPDATED, null, firstIndex);
            changeSupport.firePropertyChange(EVENT_CARD_UPDATED, null, secondIndex);
            changeSupport.firePropertyChange(EVENT_SCORE_UPDATED, null, getScore());
            if (matchesFound == (rows * cols) / 2) {
                running = false;
                changeSupport.firePropertyChange(EVENT_GAME_WON, null, Boolean.TRUE);
            }
        } else {
            // Delay flip back
            flipBackTimer = new Timer(750, e -> {
                first.setFaceUp(false);
                second.setFaceUp(false);
                changeSupport.firePropertyChange(EVENT_CARD_UPDATED, null, firstIndex);
                changeSupport.firePropertyChange(EVENT_CARD_UPDATED, null, secondIndex);
                resetSelection();
            });
            flipBackTimer.setRepeats(false);
            flipBackTimer.start();
        }
    }

    private void resetSelection() {
        firstIndex = -1;
        secondIndex = -1;
    }

    private int rowColToIndex(final int row, final int col) {
        return row * cols + col;
    }

    /**
     * @return true if all pairs are matched.
     */
    public boolean isGameOver() {
        return grid != null && matchesFound == (rows * cols) / 2;
    }

    /**
     * @return elapsed duration since start.
     */
    public Duration getElapsedTime() {
        if (startTime == null) {
            return Duration.ZERO;
        }
        Instant end = paused ? pausedAt : Instant.now();
        return Duration.between(startTime, end).minus(pausedAccum);
    }

    /**
     * Returns a simple score based on moves and time.
     */
    public int getScore() {
        long seconds = getElapsedTime().getSeconds();
        int score = (int) Math.max(0, 10000 - (moveCount * 50 + seconds * 10));
        return score;
    }

    public int getMoveCount() {
        return moveCount;
    }

    /**
     * Pauses the timer and user interactions.
     */
    public void pauseGame() {
        if (!running || paused) {
            return;
        }
        paused = true;
        pausedAt = Instant.now();
    }

    /**
     * Resumes the timer and interactions.
     */
    public void resumeGame() {
        if (!running || !paused) {
            return;
        }
        Duration pauseDuration = Duration.between(pausedAt, Instant.now());
        pausedAccum = pausedAccum.plus(pauseDuration);
        paused = false;
        pausedAt = null;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isRunning() {
        return running;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public String getTheme() {
        return theme;
    }

    /**
     * Returns a snapshot of the card grid.
     */
    public Card[] getGridSnapshot() {
        return grid == null ? new Card[0] : grid.clone();
    }

    /**
     * Adds a property change listener.
     */
    public void addListener(final PropertyChangeListener listener) {
        changeSupport.addPropertyChangeListener(listener);
    }

    /**
     * Removes a property change listener.
     */
    public void removeListener(final PropertyChangeListener listener) {
        changeSupport.removePropertyChangeListener(listener);
    }

    /**
     * Utility to find card index by coordinates.
     *
     * @param card card reference
     * @return optional index
     */
    public Optional<Integer> findCardIndex(final Card card) {
        if (grid == null) {
            return Optional.empty();
        }
        for (int i = 0; i < grid.length; i++) {
            if (grid[i] == card) {
                return Optional.of(i);
            }
        }
        return Optional.empty();
    }

    /**
     * @return map snapshot of scores/timer for UI.
     */
    public Map<String, Object> snapshotStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("moves", moveCount);
        status.put("score", getScore());
        status.put("elapsed", getElapsedTime());
        return status;
    }
}

