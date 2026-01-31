package com.myteam.memory;

import com.myteam.memory.controller.GameController;
import com.myteam.memory.controller.MenuController;
import com.myteam.memory.model.GameModel;
import com.myteam.memory.util.HighScoreStore;
import com.myteam.memory.util.ResourceLoader;
import com.myteam.memory.view.MainWindow;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Application entry point. Sets look and feel and wires controllers/views.
 */
public final class App {

    private App() {
        // Utility class.
    }

    /**
     * Main entry point.
     *
     * @param args CLI args (unused)
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> {
            setSystemLookAndFeel();
            ResourceLoader resourceLoader = new ResourceLoader();
            HighScoreStore highScoreStore = new HighScoreStore();
            GameModel model = new GameModel(resourceLoader);
            MainWindow window = new MainWindow();
            GameController gameController = new GameController(model, window, resourceLoader, highScoreStore);
            MenuController menuController = new MenuController(window, gameController);
            window.init(menuController, gameController);
            window.setVisible(true);
        });
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
    }
}


