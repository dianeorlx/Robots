package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JPanel;

public class GameWindow extends ConfirmableInternalFrame {
    private final GameVisualizer visualizer;

    public GameWindow() {
        super(
                "Игровое поле",
                true,
                true,
                true,
                true
        );

        visualizer = new GameVisualizer();
        visualizer.setPreferredSize(
                new Dimension(600, 400)
        );

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(visualizer, BorderLayout.CENTER);

        getContentPane().add(panel);

        pack();
    }

    public GameVisualizer getVisualizer() {
        return visualizer;
    }
}