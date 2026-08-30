package gui;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.JPanel;

public class GameVisualizer extends JPanel {
    private static final int ROBOT_WIDTH = 30;
    private static final int ROBOT_HEIGHT = 10;
    private static final int TARGET_SIZE = 5;

    private static final double MAX_VELOCITY = 0.1;
    private static final double MAX_ANGULAR_VELOCITY = 0.001;

    private static final int MODEL_UPDATE_PERIOD = 10;
    private static final int REDRAW_PERIOD = 50;

    private final Timer timer = initTimer();

    private volatile double robotPositionX = 100;
    private volatile double robotPositionY = 100;
    private volatile double robotDirection = 0;

    private volatile int targetPositionX = 150;
    private volatile int targetPositionY = 100;

    private static Timer initTimer() {
        return new Timer("events generator", true);
    }

    public GameVisualizer() {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                onRedrawEvent();
            }
        }, 0, REDRAW_PERIOD);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                onModelUpdateEvent();
            }
        }, 0, MODEL_UPDATE_PERIOD);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                setTargetPosition(event.getPoint());
                repaint();
            }
        });

        setDoubleBuffered(true);
    }

    protected void setTargetPosition(Point point) {
        targetPositionX = clamp(point.x, 0, Math.max(0, getWidth()));
        targetPositionY = clamp(point.y, 0, Math.max(0, getHeight()));
    }

    protected void onRedrawEvent() {
        EventQueue.invokeLater(this::repaint);
    }

    protected void onModelUpdateEvent() {
        double distanceToTarget = distance(
                targetPositionX,
                targetPositionY,
                robotPositionX,
                robotPositionY
        );

        if (distanceToTarget < 0.5) {
            return;
        }

        double angleToTarget = angleTo(
                robotPositionX,
                robotPositionY,
                targetPositionX,
                targetPositionY
        );

        double angularVelocity = calculateAngularVelocity(angleToTarget);

        moveRobot(MAX_VELOCITY, angularVelocity, MODEL_UPDATE_PERIOD);
        limitRobotPosition();
    }

    private double calculateAngularVelocity(double targetAngle) {
        double angleDifference = normalizeSignedAngle(
                targetAngle - robotDirection
        );

        if (angleDifference > 0) {
            return MAX_ANGULAR_VELOCITY;
        }

        if (angleDifference < 0) {
            return -MAX_ANGULAR_VELOCITY;
        }

        return 0;
    }

    private void moveRobot(
            double velocity,
            double angularVelocity,
            double duration
    ) {
        velocity = applyLimits(velocity, 0, MAX_VELOCITY);
        angularVelocity = applyLimits(
                angularVelocity,
                -MAX_ANGULAR_VELOCITY,
                MAX_ANGULAR_VELOCITY
        );

        double newX;
        double newY;

        if (Math.abs(angularVelocity) < 1e-12) {
            newX = robotPositionX
                    + velocity * duration * Math.cos(robotDirection);

            newY = robotPositionY
                    + velocity * duration * Math.sin(robotDirection);
        } else {
            newX = robotPositionX
                    + velocity / angularVelocity
                    * (
                    Math.sin(robotDirection + angularVelocity * duration)
                            - Math.sin(robotDirection)
            );

            newY = robotPositionY
                    - velocity / angularVelocity
                    * (
                    Math.cos(robotDirection + angularVelocity * duration)
                            - Math.cos(robotDirection)
            );
        }

        robotPositionX = newX;
        robotPositionY = newY;
        robotDirection = asNormalizedRadians(
                robotDirection + angularVelocity * duration
        );
    }

    /**
     * Не позволяет центру робота выйти за пределы панели.
     *
     * Координаты робота являются координатами его центра.
     */
    private void limitRobotPosition() {
        int halfWidth = ROBOT_WIDTH / 2;
        int halfHeight = ROBOT_HEIGHT / 2;

        double minX = halfWidth;
        double maxX = Math.max(minX, getWidth() - halfWidth);

        double minY = halfHeight;
        double maxY = Math.max(minY, getHeight() - halfHeight);

        robotPositionX = clamp(robotPositionX, minX, maxX);
        robotPositionY = clamp(robotPositionY, minY, maxY);
    }

    private static double distance(
            double x1,
            double y1,
            double x2,
            double y2
    ) {
        return Math.hypot(x1 - x2, y1 - y2);
    }

    private static double angleTo(
            double fromX,
            double fromY,
            double toX,
            double toY
    ) {
        return asNormalizedRadians(
                Math.atan2(toY - fromY, toX - fromX)
        );
    }

    private static double applyLimits(
            double value,
            double min,
            double max
    ) {
        return Math.max(min, Math.min(value, max));
    }

    private static double clamp(
            double value,
            double min,
            double max
    ) {
        return Math.max(min, Math.min(value, max));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static double asNormalizedRadians(double angle) {
        double result = angle % (2 * Math.PI);

        if (result < 0) {
            result += 2 * Math.PI;
        }

        return result;
    }

    /**
     * Преобразует угол в диапазон [-PI; PI].
     */
    private static double normalizeSignedAngle(double angle) {
        double result = angle % (2 * Math.PI);

        if (result > Math.PI) {
            result -= 2 * Math.PI;
        }

        if (result < -Math.PI) {
            result += 2 * Math.PI;
        }

        return result;
    }

    private static int round(double value) {
        return (int) Math.round(value);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D graphics2D = (Graphics2D) graphics.create();

        try {
            drawRobot(
                    graphics2D,
                    round(robotPositionX),
                    round(robotPositionY),
                    robotDirection
            );

            drawTarget(
                    graphics2D,
                    targetPositionX,
                    targetPositionY
            );
        } finally {
            graphics2D.dispose();
        }
    }

    private static void fillOval(
            Graphics graphics,
            int centerX,
            int centerY,
            int width,
            int height
    ) {
        graphics.fillOval(
                centerX - width / 2,
                centerY - height / 2,
                width,
                height
        );
    }

    private static void drawOval(
            Graphics graphics,
            int centerX,
            int centerY,
            int width,
            int height
    ) {
        graphics.drawOval(
                centerX - width / 2,
                centerY - height / 2,
                width,
                height
        );
    }

    private void drawRobot(
            Graphics2D graphics,
            int x,
            int y,
            double direction
    ) {
        AffineTransform oldTransform = graphics.getTransform();

        try {
            graphics.rotate(direction, x, y);

            graphics.setColor(Color.MAGENTA);
            fillOval(graphics, x, y, ROBOT_WIDTH, ROBOT_HEIGHT);

            graphics.setColor(Color.BLACK);
            drawOval(graphics, x, y, ROBOT_WIDTH, ROBOT_HEIGHT);

            graphics.setColor(Color.WHITE);
            fillOval(graphics, x + 10, y, 5, 5);

            graphics.setColor(Color.BLACK);
            drawOval(graphics, x + 10, y, 5, 5);
        } finally {
            graphics.setTransform(oldTransform);
        }
    }

    private void drawTarget(
            Graphics2D graphics,
            int x,
            int y
    ) {
        graphics.setColor(Color.GREEN);
        fillOval(graphics, x, y, TARGET_SIZE, TARGET_SIZE);

        graphics.setColor(Color.BLACK);
        drawOval(graphics, x, y, TARGET_SIZE, TARGET_SIZE);
    }
}