package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;

public class RobotControlWindow
        extends ConfirmableInternalFrame {

    private static final int VELOCITY_SCALE = 1000;
    private static final int ANGULAR_VELOCITY_SCALE = 100000;

    private final GameVisualizer visualizer;

    private final JSlider velocitySlider =
            new JSlider(0, VELOCITY_SCALE);

    private final JSlider angularVelocitySlider =
            new JSlider(0, ANGULAR_VELOCITY_SCALE);

    private final JSlider widthSlider =
            new JSlider(5, 100, 30);

    private final JSlider heightSlider =
            new JSlider(5, 100, 10);

    private final JLabel velocityValueLabel =
            new JLabel();

    private final JLabel angularVelocityValueLabel =
            new JLabel();

    public RobotControlWindow(GameVisualizer visualizer) {
        super(
                "Управление роботом",
                true,
                true,
                true,
                true
        );

        this.visualizer = visualizer;

        setContentPane(createContent());
        configureKeyboardControl();

        setSize(350, 400);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        10,
                        10,
                        10
                )
        );

        content.add(createControlButtons(), BorderLayout.CENTER);
        content.add(createSettingsPanel(), BorderLayout.SOUTH);

        return content;
    }

    private JPanel createControlButtons() {
        JPanel panel = new JPanel(new GridLayout(3, 3, 5, 5));

        panel.add(new JLabel());

        JButton forwardButton = new JButton("Вперёд");
        forwardButton.addActionListener(event ->
                moveForward()
        );
        panel.add(forwardButton);

        panel.add(new JLabel());

        JButton leftButton = new JButton("Влево");
        leftButton.addActionListener(event ->
                turnLeft()
        );
        panel.add(leftButton);

        JButton stopButton = new JButton("Стоп");
        stopButton.addActionListener(event ->
                stopRobot()
        );
        panel.add(stopButton);

        JButton rightButton = new JButton("Вправо");
        rightButton.addActionListener(event ->
                turnRight()
        );
        panel.add(rightButton);

        panel.add(new JLabel());

        JButton backwardButton = new JButton("Назад");
        backwardButton.addActionListener(event ->
                moveBackward()
        );
        panel.add(backwardButton);

        panel.add(new JLabel());

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(
                new GridLayout(0, 1, 5, 5)
        );

        velocitySlider.setPaintTicks(true);
        velocitySlider.setPaintLabels(true);
        velocitySlider.setMajorTickSpacing(250);

        angularVelocitySlider.setPaintTicks(true);
        angularVelocitySlider.setPaintLabels(true);
        angularVelocitySlider.setMajorTickSpacing(25000);

        widthSlider.setPaintTicks(true);
        widthSlider.setPaintLabels(true);
        widthSlider.setMajorTickSpacing(20);

        heightSlider.setPaintTicks(true);
        heightSlider.setPaintLabels(true);
        heightSlider.setMajorTickSpacing(20);

        updateSpeedLabels();

        panel.add(velocityValueLabel);
        panel.add(velocitySlider);

        panel.add(angularVelocityValueLabel);
        panel.add(angularVelocitySlider);

        panel.add(new JLabel("Ширина робота"));
        panel.add(widthSlider);

        panel.add(new JLabel("Высота робота"));
        panel.add(heightSlider);

        widthSlider.addChangeListener(event ->
                updateRobotSize()
        );

        heightSlider.addChangeListener(event ->
                updateRobotSize()
        );

        velocitySlider.addChangeListener(event ->
                updateVelocity()
        );

        angularVelocitySlider.addChangeListener(event ->
                updateAngularVelocity()
        );

        return panel;
    }

    private double getVelocity() {
        return velocitySlider.getValue()
                / (double) VELOCITY_SCALE
                * visualizer.getMaxVelocity();
    }

    private double getAngularVelocity() {
        return angularVelocitySlider.getValue()
                / (double) ANGULAR_VELOCITY_SCALE
                * visualizer.getMaxAngularVelocity();
    }

    private void moveForward() {
        visualizer.onRobotCommand(
                getVelocity(),
                0
        );
    }

    private void moveBackward() {
        visualizer.onRobotCommand(
                -getVelocity(),
                0
        );
    }

    private void turnLeft() {
        visualizer.onRobotCommand(
                0,
                -getAngularVelocity()
        );
    }

    private void turnRight() {
        visualizer.onRobotCommand(
                0,
                getAngularVelocity()
        );
    }

    private void stopRobot() {
        visualizer.onRobotStop();
    }

    private void updateRobotSize() {
        visualizer.onRobotSizeChanged(
                widthSlider.getValue(),
                heightSlider.getValue()
        );
    }

    private void updateVelocity() {
        visualizer.onRobotVelocityChanged(
                getVelocity()
        );

        updateSpeedLabels();
    }

    private void updateAngularVelocity() {
        visualizer.onRobotAngularVelocityChanged(
                getAngularVelocity()
        );

        updateSpeedLabels();
    }

    private void updateSpeedLabels() {
        velocityValueLabel.setText(
                String.format(
                        "Скорость: %.4f",
                        getVelocity()
                )
        );

        angularVelocityValueLabel.setText(
                String.format(
                        "Угловая скорость: %.7f",
                        getAngularVelocity()
                )
        );
    }

    public int getVelocitySliderValue() {
        return velocitySlider.getValue();
    }

    public int getAngularVelocitySliderValue() {
        return angularVelocitySlider.getValue();
    }

    public int getWidthSliderValue() {
        return widthSlider.getValue();
    }

    public int getHeightSliderValue() {
        return heightSlider.getValue();
    }

    public void restoreSettings(
            int velocity,
            int angularVelocity,
            int width,
            int height
    ) {
        velocitySlider.setValue(
                clampSliderValue(
                        velocitySlider,
                        velocity
                )
        );

        angularVelocitySlider.setValue(
                clampSliderValue(
                        angularVelocitySlider,
                        angularVelocity
                )
        );

        widthSlider.setValue(
                clampSliderValue(
                        widthSlider,
                        width
                )
        );

        heightSlider.setValue(
                clampSliderValue(
                        heightSlider,
                        height
                )
        );

        updateRobotSize();
        updateSpeedLabels();
    }

    private static int clampSliderValue(
            JSlider slider,
            int value
    ) {
        return Math.max(
                slider.getMinimum(),
                Math.min(
                        slider.getMaximum(),
                        value
                )
        );
    }

    private void configureKeyboardControl() {
        JComponent component = getRootPane();

        component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_W, 0),
                "moveForward"
        );

        component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, 0),
                "moveBackward"
        );

        component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_A, 0),
                "turnLeft"
        );

        component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_D, 0),
                "turnRight"
        );

        component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                "stopRobot"
        );

        component.getActionMap().put(
                "moveForward",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        moveForward();
                    }
                }
        );

        component.getActionMap().put(
                "moveBackward",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        moveBackward();
                    }
                }
        );

        component.getActionMap().put(
                "turnLeft",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        turnLeft();
                    }
                }
        );

        component.getActionMap().put(
                "turnRight",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        turnRight();
                    }
                }
        );

        component.getActionMap().put(
                "stopRobot",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        stopRobot();
                    }
                }
        );
    }
}