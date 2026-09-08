package gui;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class ApplicationProfile
        implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int mainWindowX;
    private final int mainWindowY;
    private final int mainWindowWidth;
    private final int mainWindowHeight;
    private final int mainWindowState;

    private final List<WindowProfile> windows;

    public ApplicationProfile(
            int mainWindowX,
            int mainWindowY,
            int mainWindowWidth,
            int mainWindowHeight,
            int mainWindowState,
            List<WindowProfile> windows
    ) {
        this.mainWindowX = mainWindowX;
        this.mainWindowY = mainWindowY;
        this.mainWindowWidth = mainWindowWidth;
        this.mainWindowHeight = mainWindowHeight;
        this.mainWindowState = mainWindowState;
        this.windows = new ArrayList<>(windows);
    }

    public int getMainWindowX() {
        return mainWindowX;
    }

    public int getMainWindowY() {
        return mainWindowY;
    }

    public int getMainWindowWidth() {
        return mainWindowWidth;
    }

    public int getMainWindowHeight() {
        return mainWindowHeight;
    }

    public int getMainWindowState() {
        return mainWindowState;
    }

    public List<WindowProfile> getWindows() {
        return new ArrayList<>(windows);
    }
}