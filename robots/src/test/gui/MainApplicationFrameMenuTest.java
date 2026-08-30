package gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

import org.junit.jupiter.api.Test;

class MainApplicationFrameMenuTest {
    @Test
    void menuBarShouldContainApplicationMenu() {
        MainApplicationFrame frame =
                new MainApplicationFrame();

        try {
            JMenuBar menuBar = frame.generateMenuBar();

            JMenu applicationMenu = findMenu(
                    menuBar,
                    "Приложение"
            );

            assertNotNull(applicationMenu);
        } finally {
            frame.dispose();
        }
    }

    @Test
    void applicationMenuShouldContainExitItem() {
        MainApplicationFrame frame =
                new MainApplicationFrame();

        try {
            JMenuBar menuBar = frame.generateMenuBar();

            JMenu applicationMenu = findMenu(
                    menuBar,
                    "Приложение"
            );

            assertNotNull(applicationMenu);
            assertEquals(1, applicationMenu.getItemCount());

            JMenuItem exitItem = applicationMenu.getItem(0);

            assertEquals("Выйти", exitItem.getText());
            assertEquals("exit", exitItem.getActionCommand());
        } finally {
            frame.dispose();
        }
    }

    private static JMenu findMenu(
            JMenuBar menuBar,
            String title
    ) {
        for (int index = 0; index < menuBar.getMenuCount(); index++) {
            JMenu menu = menuBar.getMenu(index);

            if (menu != null && title.equals(menu.getText())) {
                return menu;
            }
        }

        return null;
    }
}