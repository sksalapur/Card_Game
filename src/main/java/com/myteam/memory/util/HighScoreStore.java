package com.myteam.memory.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Persists high scores in user home directory.
 */
public class HighScoreStore {
    private static final int MAX_SCORES = 10;
    private final Path storagePath;
    private final ObjectMapper mapper = new ObjectMapper();

    public HighScoreStore() {
        String userHome = System.getProperty("user.home");
        Path dir = Path.of(userHome, ".memory-card-game");
        this.storagePath = dir.resolve("highscores.json");
        try {
            Files.createDirectories(dir);
            if (!Files.exists(storagePath)) {
                Files.createFile(storagePath);
                mapper.writeValue(storagePath.toFile(), new ArrayList<ScoreEntry>());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize high score storage", e);
        }
    }

    /**
     * Adds a new score entry and persists it.
     */
    public synchronized void addScore(final String name, final int rows, final int cols,
                                      final int moves, final Duration time, final int score) {
        List<ScoreEntry> scores = readScores();
        scores.add(new ScoreEntry(name, Instant.now().toString(), rows + "x" + cols, moves,
                time.toSeconds(), score));
        scores.sort(Comparator.comparingInt(ScoreEntry::score).reversed());
        if (scores.size() > MAX_SCORES) {
            scores = scores.subList(0, MAX_SCORES);
        }
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(storagePath.toFile(), scores);
        } catch (IOException e) {
            javax.swing.SwingUtilities.invokeLater(() ->
                    javax.swing.JOptionPane.showMessageDialog(null,
                            "Failed to save high scores:\n" + e.getMessage(),
                            "Save Error", javax.swing.JOptionPane.ERROR_MESSAGE));
        }
    }

    /**
     * Reads scores from disk, returning an empty list on error.
     */
    public synchronized List<ScoreEntry> readScores() {
        try {
            byte[] data = Files.readAllBytes(storagePath);
            if (data.length == 0) {
                return new ArrayList<>();
            }
            return mapper.readValue(data, new TypeReference<>() {
            });
        } catch (IOException e) {
            javax.swing.SwingUtilities.invokeLater(() ->
                    javax.swing.JOptionPane.showMessageDialog(null,
                            "Failed to load high scores:\n" + e.getMessage(),
                            "Load Error", javax.swing.JOptionPane.ERROR_MESSAGE));
            return new ArrayList<>();
        }
    }

    /**
     * Value record for score entries.
     *
     * @param player name
     * @param timestamp ISO timestamp
     * @param grid grid size string
     * @param moves move count
     * @param seconds duration seconds
     * @param score score value
     */
    public record ScoreEntry(String player, String timestamp, String grid, int moves,
                             long seconds, int score) {
    }
}

