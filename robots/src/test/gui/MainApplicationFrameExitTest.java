package gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;

import org.junit.jupiter.api.Test;

class MainApplicationFrameExitTest {
    @Test
    void applicationShouldTerminateAfterConfirmation() {
        TestableMainApplicationFrame frame =
                new TestableMainApplicationFrame(
                        new StubConfirmationService(true)
                );

        try {
            frame.exitApplication();

            assertTrue(frame.isTerminated());
        } finally {
            frame.dispose();
        }
    }

    @Test
    void applicationShouldNotTerminateAfterCancellation() {
        TestableMainApplicationFrame frame =
                new TestableMainApplicationFrame(
                        new StubConfirmationService(false)
                );

        try {
            frame.exitApplication();

            assertFalse(frame.isTerminated());
        } finally {
            frame.dispose();
        }
    }

    private static final class TestableMainApplicationFrame
            extends MainApplicationFrame {

        private boolean terminated;

        private TestableMainApplicationFrame(
                CloseConfirmationService confirmationService
        ) {
            super(confirmationService);
        }

        @Override
        protected void terminateApplication() {
            terminated = true;
            dispose();
        }

        private boolean isTerminated() {
            return terminated;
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