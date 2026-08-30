package log;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Источник сообщений журнала.
 *
 * Хранит только последние m_iQueueLength сообщений.
 * Слушатели хранятся через WeakReference, чтобы источник лога
 * не удерживал окна в памяти после их удаления.
 */
public class LogWindowSource {
    private final int m_iQueueLength;

    private final Deque<LogEntry> m_messages;
    private final List<WeakReference<LogChangeListener>> m_listeners;

    public LogWindowSource(int iQueueLength) {
        if (iQueueLength <= 0) {
            throw new IllegalArgumentException(
                    "Queue length must be greater than zero"
            );
        }

        m_iQueueLength = iQueueLength;
        m_messages = new ArrayDeque<>(iQueueLength);
        m_listeners = new ArrayList<>();
    }

    /**
     * Регистрирует слушателя.
     *
     * Слушатель хранится слабо и не препятствует сборке мусора.
     */
    public void registerListener(LogChangeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException(
                    "Listener must not be null"
            );
        }

        synchronized (m_listeners) {
            removeDeadListeners();

            for (WeakReference<LogChangeListener> reference : m_listeners) {
                LogChangeListener registered = reference.get();

                if (registered == listener) {
                    return;
                }
            }

            m_listeners.add(new WeakReference<>(listener));
        }
    }

    /**
     * Удаляет слушателя.
     */
    public void unregisterListener(LogChangeListener listener) {
        if (listener == null) {
            return;
        }

        synchronized (m_listeners) {
            Iterator<WeakReference<LogChangeListener>> iterator =
                    m_listeners.iterator();

            while (iterator.hasNext()) {
                LogChangeListener registered =
                        iterator.next().get();

                if (registered == null || registered == listener) {
                    iterator.remove();
                }
            }
        }
    }

    /**
     * Добавляет сообщение в журнал.
     *
     * Если очередь заполнена, удаляется самое старое сообщение.
     */
    public void append(
            LogLevel logLevel,
            String strMessage
    ) {
        LogEntry entry = new LogEntry(logLevel, strMessage);

        synchronized (m_messages) {
            if (m_messages.size() >= m_iQueueLength) {
                m_messages.removeFirst();
            }

            m_messages.addLast(entry);
        }

        notifyListeners();
    }

    public int size() {
        synchronized (m_messages) {
            return m_messages.size();
        }
    }

    /**
     * Возвращает часть сообщений, начиная с позиции startFrom.
     */
    public Iterable<LogEntry> range(
            int startFrom,
            int count
    ) {
        if (startFrom < 0 || count <= 0) {
            return Collections.emptyList();
        }

        synchronized (m_messages) {
            if (startFrom >= m_messages.size()) {
                return Collections.emptyList();
            }

            List<LogEntry> messages =
                    new ArrayList<>(m_messages);

            int indexTo = Math.min(
                    startFrom + count,
                    messages.size()
            );

            return new ArrayList<>(
                    messages.subList(startFrom, indexTo)
            );
        }
    }

    /**
     * Возвращает копию всех сообщений.
     */
    public Iterable<LogEntry> all() {
        synchronized (m_messages) {
            return new ArrayList<>(m_messages);
        }
    }

    private void notifyListeners() {
        List<LogChangeListener> activeListeners =
                new ArrayList<>();

        synchronized (m_listeners) {
            Iterator<WeakReference<LogChangeListener>> iterator =
                    m_listeners.iterator();

            while (iterator.hasNext()) {
                LogChangeListener listener =
                        iterator.next().get();

                if (listener == null) {
                    iterator.remove();
                } else {
                    activeListeners.add(listener);
                }
            }
        }

        for (LogChangeListener listener : activeListeners) {
            listener.onLogChanged();
        }
    }

    private void removeDeadListeners() {
        Iterator<WeakReference<LogChangeListener>> iterator =
                m_listeners.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().get() == null) {
                iterator.remove();
            }
        }
    }
}