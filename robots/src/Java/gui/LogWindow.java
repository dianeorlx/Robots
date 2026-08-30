package gui;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.TextArea;

import javax.swing.JPanel;

import log.LogChangeListener;
import log.LogEntry;
import log.LogWindowSource;

public class LogWindow
        extends ConfirmableInternalFrame
        implements LogChangeListener {

    private final LogWindowSource logSource;
    private final TextArea logContent;

    public LogWindow(LogWindowSource logSource) {
        super("Протокол работы", true, true, true, true);

        this.logSource = logSource;
        this.logContent = new TextArea();

        logSource.registerListener(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(logContent, BorderLayout.CENTER);

        getContentPane().add(panel);

        setSize(300, 500);

        updateLogContent();
    }

    private void updateLogContent() {
        StringBuilder content = new StringBuilder();

        for (LogEntry entry : logSource.all()) {
            content.append(entry.getMessage()).append('\n');
        }

        logContent.setText(content.toString());
    }

    @Override
    public void onLogChanged() {
        EventQueue.invokeLater(this::updateLogContent);
    }
}