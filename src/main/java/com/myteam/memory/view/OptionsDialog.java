package com.myteam.memory.view;

import com.myteam.memory.controller.GameController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Options dialog to select grid and theme, then start game.
 */
public class OptionsDialog extends JDialog {
    private final JComboBox<String> gridSelector = new JComboBox<>(new String[]{"2x2", "4x4", "6x6"});
    private final JComboBox<String> themeSelector = new JComboBox<>(new String[]{"theme1", "theme2"});
    private final JTextField nameField = new JTextField("Player");

    public OptionsDialog(final MainWindow owner, final GameController gameController) {
        super(owner, "Options", true);
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Grid size:"));
        form.add(gridSelector);
        form.add(new JLabel("Theme:"));
        form.add(themeSelector);
        form.add(new JLabel("Player name:"));
        form.add(nameField);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton start = new JButton("Start");
        start.addActionListener(e -> {
            String grid = (String) gridSelector.getSelectedItem();
            String[] parts = grid.split("x");
            int rows = Integer.parseInt(parts[0]);
            int cols = Integer.parseInt(parts[1]);
            String theme = (String) themeSelector.getSelectedItem();
            gameController.startNewGame(rows, cols, theme);
            dispose();
        });
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        buttons.add(start);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }
}


