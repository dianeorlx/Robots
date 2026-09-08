package gui;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import log.Logger;

public class MainApplicationFrame extends JFrame {
    private final JDesktopPane desktopPane =
            new JDesktopPane();

    private static final String LOG_WINDOW_ID = "log";
    private static final String GAME_WINDOW_ID = "game";
    private static final String CONTROL_WINDOW_ID = "control";

    private final CloseConfirmationService confirmationService;
    private final ProfileConfirmationService profileConfirmationService;
    private final ProfileStorage profileStorage;

    private LogWindow logWindow;
    private GameWindow gameWindow;
    private RobotControlWindow controlWindow;

    public MainApplicationFrame() {
        this(
                new DialogCloseConfirmationService(),
                new DialogProfileConfirmationService(),
                defaultProfileStorage()
        );
    }

    private static ProfileStorage defaultProfileStorage() {
        Path profilePath = Paths.get(
                System.getProperty("user.home"),
                ".robots",
                "profile.dat"
        );

        return new ProfileStorage(profilePath);
    }

    MainApplicationFrame(
            CloseConfirmationService confirmationService,
            ProfileConfirmationService profileConfirmationService,
            ProfileStorage profileStorage
    ) {
        super("Robots");

        this.confirmationService = confirmationService;
        this.profileConfirmationService =
                profileConfirmationService;
        this.profileStorage = profileStorage;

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

        logWindow = createLogWindow();
        logWindow.setName(LOG_WINDOW_ID);
        addWindow(logWindow);

        gameWindow = createGameWindow();
        gameWindow.setName(GAME_WINDOW_ID);
        addWindow(gameWindow);

        controlWindow = new RobotControlWindow(
                gameWindow.getVisualizer()
        );

        controlWindow.setName(CONTROL_WINDOW_ID);
        controlWindow.setLocation(10, 300);
        addWindow(controlWindow);

        setJMenuBar(generateMenuBar());

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                exitApplication();
            }
        });

        restoreSavedProfileIfNeeded();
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

    protected GameWindow createGameWindow() {
        GameWindow gameWindow = new GameWindow();

        gameWindow.setSize(600, 400);
        gameWindow.setLocation(350, 10);

        return gameWindow;
    }

    protected void addWindow(
            javax.swing.JInternalFrame frame
    ) {
        desktopPane.add(frame);
        frame.setVisible(true);
    }

    void exitApplication() {
        if (!CloseConfirmation.confirmClose(
                this,
                getTitle()
        )) {
            return;
        }

        saveCurrentProfile();
        terminateApplication();
    }

    protected void terminateApplication() {
        dispose();
        System.exit(0);
    }

    void saveCurrentProfile() {
        ApplicationProfile profile =
                createCurrentProfile();

        try {
            profileStorage.save(profile);
        } catch (IOException exception) {
            Logger.debug(
                    "Не удалось сохранить профиль: "
                            + exception.getMessage()
            );
        }
    }

    ApplicationProfile createCurrentProfile() {
        List<WindowProfile> windows =
                new ArrayList<>();

        windows.add(createWindowProfile(
                LOG_WINDOW_ID,
                logWindow
        ));

        windows.add(createWindowProfile(
                GAME_WINDOW_ID,
                gameWindow
        ));

        windows.add(createControlWindowProfile());

        return new ApplicationProfile(
                getX(),
                getY(),
                getWidth(),
                getHeight(),
                getExtendedState(),
                windows
        );
    }

    private WindowProfile createControlWindowProfile() {
        return new WindowProfile(
                CONTROL_WINDOW_ID,
                controlWindow.isVisible(),
                controlWindow.getX(),
                controlWindow.getY(),
                controlWindow.getWidth(),
                controlWindow.getHeight(),
                controlWindow.isMaximum(),
                controlWindow.isIcon(),
                controlWindow.getVelocitySliderValue(),
                controlWindow.getAngularVelocitySliderValue(),
                controlWindow.getWidthSliderValue(),
                controlWindow.getHeightSliderValue()
        );
    }

    private WindowProfile createWindowProfile(
            String windowId,
            JInternalFrame window
    ) {
        return new WindowProfile(
                windowId,
                window.isVisible(),
                window.getX(),
                window.getY(),
                window.getWidth(),
                window.getHeight(),
                window.isMaximum(),
                window.isIcon()
        );
    }

    private void restoreSavedProfileIfNeeded() {
        if (!profileStorage.exists()) {
            return;
        }

        if (!profileConfirmationService.confirmRestore(
                this
        )) {
            return;
        }

        Optional<ApplicationProfile> profile =
                profileStorage.load();

        profile.ifPresent(this::restoreProfile);
    }

    void restoreProfile(ApplicationProfile profile) {
        setBounds(
                profile.getMainWindowX(),
                profile.getMainWindowY(),
                profile.getMainWindowWidth(),
                profile.getMainWindowHeight()
        );

        setExtendedState(
                profile.getMainWindowState()
        );

        for (WindowProfile windowProfile :
                profile.getWindows()) {

            restoreWindow(windowProfile);
        }
    }

    private void restoreWindow(
            WindowProfile profile
    ) {
        JInternalFrame window =
                findWindow(profile.getWindowId());

        if (window == null) {
            return;
        }

        window.setBounds(
                profile.getX(),
                profile.getY(),
                profile.getWidth(),
                profile.getHeight()
        );

        window.setVisible(
                profile.isVisible()
        );

        if (CONTROL_WINDOW_ID.equals(profile.getWindowId())
                && window instanceof RobotControlWindow control
                && profile.getVelocity() != null
                && profile.getAngularVelocity() != null
                && profile.getRobotWidth() != null
                && profile.getRobotHeight() != null) {

            control.restoreSettings(
                    profile.getVelocity(),
                    profile.getAngularVelocity(),
                    profile.getRobotWidth(),
                    profile.getRobotHeight()
            );
        }

        try {
            window.setMaximum(
                    profile.isMaximized()
            );

            window.setIcon(
                    profile.isIconified()
            );
        } catch (
                java.beans.PropertyVetoException exception
        ) {
            Logger.debug(
                    "Не удалось восстановить состояние окна"
            );
        }
    }

    private JInternalFrame findWindow(String windowId) {
        if (LOG_WINDOW_ID.equals(windowId)) {
            return logWindow;
        }

        if (GAME_WINDOW_ID.equals(windowId)) {
            return gameWindow;
        }

        if (CONTROL_WINDOW_ID.equals(windowId)) {
            return controlWindow;
        }

        return null;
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
        JMenuItem item = new JMenuItem(
                "Выйти",
                KeyEvent.VK_X
        );

        item.setActionCommand("exit");
        item.setAccelerator(
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_Q,
                        InputEvent.CTRL_DOWN_MASK
                )
        );

        item.addActionListener(
                event -> exitApplication()
        );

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

        JMenuItem item = new JMenuItem(
                "Сообщение в лог"
        );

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
            Logger.debug(
                    "Не удалось изменить схему отображения"
            );
        }
    }
}