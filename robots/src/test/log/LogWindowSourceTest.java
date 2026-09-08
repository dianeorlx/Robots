package log;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class LogWindowSourceTest {
    @Test
    void shouldStoreMessagesUpToQueueLimit() {
        LogWindowSource source = new LogWindowSource(3);

        source.append(LogLevel.Info, "one");
        source.append(LogLevel.Info, "two");
        source.append(LogLevel.Info, "three");

        assertEquals(3, source.size());
    }

    @Test
    void shouldRemoveOldestMessageWhenQueueIsFull() {
        LogWindowSource source = new LogWindowSource(3);

        source.append(LogLevel.Info, "one");
        source.append(LogLevel.Info, "two");
        source.append(LogLevel.Info, "three");
        source.append(LogLevel.Info, "four");

        List<LogEntry> messages = toList(source.all());

        assertEquals(3, messages.size());
        assertEquals("two", messages.get(0).getMessage());
        assertEquals("three", messages.get(1).getMessage());
        assertEquals("four", messages.get(2).getMessage());
    }

    @Test
    void shouldReturnMessagesInInsertionOrder() {
        LogWindowSource source = new LogWindowSource(5);

        source.append(LogLevel.Info, "first");
        source.append(LogLevel.Info, "second");

        List<LogEntry> messages = toList(source.all());

        assertEquals("first", messages.get(0).getMessage());
        assertEquals("second", messages.get(1).getMessage());
    }

    @Test
    void rangeShouldReturnRequestedMessages() {
        LogWindowSource source = new LogWindowSource(5);

        source.append(LogLevel.Info, "zero");
        source.append(LogLevel.Info, "one");
        source.append(LogLevel.Info, "two");
        source.append(LogLevel.Info, "three");

        List<LogEntry> messages =
                toList(source.range(1, 2));

        assertEquals(2, messages.size());
        assertEquals("one", messages.get(0).getMessage());
        assertEquals("two", messages.get(1).getMessage());
    }

    @Test
    void rangeShouldReturnEmptyListForInvalidStart() {
        LogWindowSource source = new LogWindowSource(5);

        source.append(LogLevel.Info, "message");

        assertEquals(
                0,
                toList(source.range(-1, 1)).size()
        );

        assertEquals(
                0,
                toList(source.range(10, 1)).size()
        );
    }

    @Test
    void rangeShouldReturnEmptyListForInvalidCount() {
        LogWindowSource source = new LogWindowSource(5);

        source.append(LogLevel.Info, "message");

        assertEquals(
                0,
                toList(source.range(0, 0)).size()
        );

        assertEquals(
                0,
                toList(source.range(0, -1)).size()
        );
    }

    @Test
    void shouldNotifyRegisteredListener() {
        LogWindowSource source = new LogWindowSource(5);
        TestListener listener = new TestListener();

        source.registerListener(listener);
        source.append(LogLevel.Info, "message");

        assertEquals(1, listener.notifications);
    }

    @Test
    void shouldStopNotifyingUnregisteredListener() {
        LogWindowSource source = new LogWindowSource(5);
        TestListener listener = new TestListener();

        source.registerListener(listener);
        source.unregisterListener(listener);

        source.append(LogLevel.Info, "message");

        assertEquals(0, listener.notifications);
    }

    @Test
    void shouldNotRegisterSameListenerTwice() {
        LogWindowSource source = new LogWindowSource(5);
        TestListener listener = new TestListener();

        source.registerListener(listener);
        source.registerListener(listener);

        source.append(LogLevel.Info, "message");

        assertEquals(1, listener.notifications);
    }

    @Test
    void shouldRejectNonPositiveQueueLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LogWindowSource(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LogWindowSource(-1)
        );
    }

    @Test
    void shouldRejectNullListener() {
        LogWindowSource source = new LogWindowSource(5);

        assertThrows(
                IllegalArgumentException.class,
                () -> source.registerListener(null)
        );
    }

    @Test
    void allShouldReturnCopyOfMessages() {
        LogWindowSource source = new LogWindowSource(5);
        source.append(LogLevel.Info, "message");

        List<LogEntry> messages = toList(source.all());
        messages.clear();

        assertEquals(1, source.size());
    }

    private static List<LogEntry> toList(
            Iterable<LogEntry> iterable
    ) {
        List<LogEntry> result = new ArrayList<>();

        for (LogEntry entry : iterable) {
            result.add(entry);
        }

        return result;
    }

    private static final class TestListener
            implements LogChangeListener {

        private int notifications;

        @Override
        public void onLogChanged() {
            notifications++;
        }
    }
}