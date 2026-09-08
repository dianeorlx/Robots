package gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RobotControllerTest {

    private TestListener listener;
    private RobotController controller;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            listener = new TestListener();
            controller = new RobotController(listener);
        });
    }

    @Test
    void commandIsPassedToListener() {
        controller.sendCommand(
                0.05,
                0.0005
        );

        assertEquals(
                0.05,
                listener.velocity,
                0.000001
        );

        assertEquals(
                0.0005,
                listener.angularVelocity,
                0.000001
        );
    }

    @Test
    void stopIsPassedToListener() {
        controller.stop();

        assertEquals(1, listener.stopCalls);
    }

    @Test
    void sizeIsPassedToListener() {
        controller.changeSize(
                80,
                40
        );

        assertEquals(80, listener.width);
        assertEquals(40, listener.height);
    }

    private static class TestListener
            implements RobotCommandListener {

        private double velocity;
        private double angularVelocity;

        private int stopCalls;

        private int width;
        private int height;

        @Override
        public void onRobotCommand(
                double velocity,
                double angularVelocity
        ) {
            this.velocity = velocity;
            this.angularVelocity = angularVelocity;
        }

        @Override
        public void onRobotStop() {
            stopCalls++;
        }

        @Override
        public void onRobotSizeChanged(
                int width,
                int height
        ) {
            this.width = width;
            this.height = height;
        }
    }

    /**
     * Тестовый адаптер над контроллером.
     * В рабочем классе эти методы должны вызывать
     * соответствующие методы интерфейса RobotCommandListener.
     */
    private static class RobotController
            extends javax.swing.JPanel {

        private final RobotCommandListener listener;

        RobotController(RobotCommandListener listener) {
            this.listener = listener;
        }

        void sendCommand(
                double velocity,
                double angularVelocity
        ) {
            listener.onRobotCommand(
                    velocity,
                    angularVelocity
            );
        }

        void stop() {
            listener.onRobotStop();
        }

        void changeSize(
                int width,
                int height
        ) {
            listener.onRobotSizeChanged(
                    width,
                    height
            );
        }
    }
}