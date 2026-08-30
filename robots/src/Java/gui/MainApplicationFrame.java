package gui;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import log.Logger;

public class MainApplicationFrame extends JFrame {
    private final JDesktopPane desktopPane = new JDesktopPane();

    private final CloseConfirmationService confirmationService;

    public MainApplicationFrame() {
        this(new DialogCloseConfirmationService());
    }

    MainApplicationFrame(
            CloseConfirmationService confirmationService
    ) {
        super("Robots");

        this.confirmationService = confirmationService;

        int inset = 50;

        Dimension screenSize =
                Toolkit.getDefaultToolkit().getScreenSize();

        setBounds(
                inset,
                inset,
                screenSize.width - inset * 2,
                screenSize.height - inset * 2
        );

        setContentPane(desktopPane);

        LogWindow logWindow = createLogWindow();
        addWindow(logWindow);

        GameWindow gameWindow = new GameWindow();
        gameWindow.setSize(400, 400);
        addWindow(gameWindow);

        setJMenuBar(generateMenuBar());

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                exitApplication();
            }
        });
    }

    protected LogWindow createLogWindow() {
        LogWindow logWindow =
                new LogWindow(Logger.getDefaultLogSource());

        logWindow.setLocation(10, 10);
        logWindow.setSize(300, 800);

        setMinimumSize(logWindow.getSize());

        Logger.debug("Протокол работает");

        return logWindow;
    }

    protected void addWindow(javax.swing.JInternalFrame frame) {
        desktopPane.add(frame);
        frame.setVisible(true);
    }

    void exitApplication() {
        if (CloseConfirmation.confirmClose(this, getTitle())) {
            terminateApplication();
        }
    }

    protected void terminateApplication() {
        dispose();
        System.exit(0);
    }

    JMenuBar generateMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        menuBar.add(createLookAndFeelMenu());
        menuBar.add(createTestMenu());
        menuBar.add(createApplicationMenu());

        return menuBar;
    }

    private JMenu createApplicationMenu() {
        JMenu menu = new JMenu("Приложение");
        menu.setMnemonic(KeyEvent.VK_A);
        menu.add(createExitMenuItem());

        return menu;
    }

    private JMenuItem createExitMenuItem() {
        JMenuItem item = new JMenuItem("Выйти", KeyEvent.VK_X);

        item.setActionCommand("exit");
        item.setAccelerator(
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_Q,
                        InputEvent.CTRL_DOWN_MASK
                )
        );

        item.addActionListener(event -> exitApplication());

        return item;
    }

    private JMenu createLookAndFeelMenu() {
        JMenu menu = new JMenu("Режим отображения");

        menu.add(createLookAndFeelItem(
                "Системная схема",
                UIManager.getSystemLookAndFeelClassName()
        ));

        menu.add(createLookAndFeelItem(
                "Универсальная схема",
                UIManager.getCrossPlatformLookAndFeelClassName()
        ));

        return menu;
    }

    private JMenuItem createLookAndFeelItem(
            String title,
            String lookAndFeelClassName
    ) {
        JMenuItem item = new JMenuItem(title);

        item.addActionListener(event -> {
            setLookAndFeel(lookAndFeelClassName);
            revalidate();
            repaint();
        });

        return item;
    }

    private JMenu createTestMenu() {
        JMenu menu = new JMenu("Тесты");

        JMenuItem item = new JMenuItem("Сообщение в лог");
        item.addActionListener(event ->
                Logger.debug("Новая строка")
        );

        menu.add(item);

        return menu;
    }

    private void setLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (
                ClassNotFoundException
                | InstantiationException
                | IllegalAccessException
                | UnsupportedLookAndFeelException exception
        ) {
            Logger.debug("Не удалось изменить схему отображения");
        }
    }
}