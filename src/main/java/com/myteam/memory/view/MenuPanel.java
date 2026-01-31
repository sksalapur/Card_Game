package com.myteam.memory.view;

import com.myteam.memory.controller.MenuController;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Font;

/**
 * Main menu panel.
 */
public class MenuPanel extends JPanel {
    private final MenuController menuController;

    public MenuPanel(final MenuController menuController) {
        this.menuController = menuController;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Memory Card Game", SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));

        JButton start = new JButton("Start Game");
        start.addActionListener(e -> menuController.startDefaultGame());
        start.setAlignmentX(CENTER_ALIGNMENT);

        JButton options = new JButton("Options");
        options.addActionListener(e -> menuController.openOptionsDialog());
        options.setAlignmentX(CENTER_ALIGNMENT);

        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> System.exit(0));
        exit.setAlignmentX(CENTER_ALIGNMENT);

        add(Box.createVerticalGlue());
        add(title);
        add(Box.createVerticalStrut(30));
        add(start);
        add(Box.createVerticalStrut(10));
        add(options);
        add(Box.createVerticalStrut(10));
        add(exit);
        add(Box.createVerticalGlue());
    }

    public MenuController getMenuController() {
        return menuController;
    }
}


