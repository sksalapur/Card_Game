package com.myteam.memory.view;

import com.myteam.memory.controller.GameController;
import com.myteam.memory.controller.MenuController;
import com.myteam.memory.util.ResourceLoader;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.KeyEvent;

/**
 * Top-level frame with CardLayout switching between menu and game panels.
 */
public class MainWindow extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);
    private MenuPanel menuPanel;
    private GamePanel gamePanel;

    public MainWindow() {
        super("Memory Card Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 700));
        setLocationRelativeTo(null);
        setJMenuBar(buildMenuBar());
        add(container);
    }

    /**
     * Initializes the view components.
     */
    public void init(final MenuController menuController, final GameController gameController) {
        this.menuPanel = new MenuPanel(menuController);
        container.add(menuPanel, "menu");
        cardLayout.show(container, "menu");
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);
        JMenuItem newGame = new JMenuItem("New Game");
        newGame.addActionListener(e -> {
            if (menuPanel != null) {
                menuPanel.getMenuController().startDefaultGame();
            }
        });
        JMenuItem options = new JMenuItem("Options");
        options.addActionListener(e -> {
            if (menuPanel != null) {
                menuPanel.getMenuController().openOptionsDialog();
            }
        });
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        gameMenu.add(newGame);
        gameMenu.add(options);
        gameMenu.addSeparator();
        gameMenu.add(exit);
        menuBar.add(gameMenu);
        return menuBar;
    }

    /**
     * Shows menu card.
     */
    public void showMenu() {
        cardLayout.show(container, "menu");
    }

    /**
     * Shows game panel, creating it on demand.
     */
    public GamePanel showGamePanel(final int rows, final int cols, final ResourceLoader loader) {
        if (gamePanel != null) {
            container.remove(gamePanel);
        }
        gamePanel = new GamePanel(rows, cols, loader);
        container.add(gamePanel, "game");
        cardLayout.show(container, "game");
        revalidate();
        repaint();
        return gamePanel;
    }

    /**
     * Opens options dialog.
     */
    public void showOptionsDialog(final GameController gameController) {
        OptionsDialog dialog = new OptionsDialog(this, gameController);
        dialog.setVisible(true);
    }
}


