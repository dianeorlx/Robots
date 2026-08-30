package gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;

import org.junit.jupiter.api.Test;

class ConfirmableInternalFrameTest {
    @Test
    void windowShouldCloseAfterConfirmation() {
        TestableInternalFrame frame =
                new TestableInternalFrame(
                        new StubConfirmationService(true)
                );

        frame.setVisible(true);
        frame.closeWithConfirmation();

        assertFalse(frame.isVisible());
        assertTrue(frame.isClosed());
    }

    @Test
    void windowShouldRemainOpenAfterCancellation() {
        TestableInternalFrame frame =
                new TestableInternalFrame(
                        new StubConfirmationService(false)
                );

        frame.setVisible(true);
        frame.closeWithConfirmation();

        assertTrue(frame.isVisible());
        assertFalse(frame.isClosed());
    }

    private static final class TestableInternalFrame
            extends ConfirmableInternalFrame {

        private TestableInternalFrame(
                CloseConfirmationService confirmationService
        ) {
            super(
                    "Тестовое окно",
                    true,
                    true,
                    true,
                    true,
                    confirmationService
            );
        }
    }

    private static final class StubConfirmationService
            implements CloseConfirmationService {

        private final boolean result;

        private StubConfirmationService(boolean result) {
            this.result = result;
        }

        @Override
        public boolean confirm(
                Component parent,
                String title
        ) {
            return result;
        }
    }
}