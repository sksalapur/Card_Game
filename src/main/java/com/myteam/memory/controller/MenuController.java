package com.myteam.memory.controller;

import com.myteam.memory.view.MainWindow;

import javax.swing.SwingUtilities;

/**
 * Controller for menu interactions.
 */
public class MenuController {
    private final MainWindow mainWindow;
    private final GameController gameController;

    public MenuController(final MainWindow mainWindow, final GameController gameController) {
        this.mainWindow = mainWindow;
        this.gameController = gameController;
    }

    /**
     * Starts a new game with defaults (4x4, theme1).
     */
    public void startDefaultGame() {
        SwingUtilities.invokeLater(() -> gameController.startNewGame(4, 4, "theme1"));
    }

    /**
     * Opens options dialog.
     */
    public void openOptionsDialog() {
        mainWindow.showOptionsDialog(gameController);
    }

    /**
     * Returns to main menu.
     */
    public void showMenu() {
        mainWindow.showMenu();
    }
}


