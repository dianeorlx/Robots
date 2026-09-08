package gui;

import java.io.Serializable;

public final class WindowProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String windowId;
    private final boolean visible;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final boolean maximized;
    private final boolean iconified;

    private final Integer velocity;
    private final Integer angularVelocity;
    private final Integer robotWidth;
    private final Integer robotHeight;

    public WindowProfile(
            String windowId,
            boolean visible,
            int x,
            int y,
            int width,
            int height,
            boolean maximized,
            boolean iconified
    ) {
        this(
                windowId,
                visible,
                x,
                y,
                width,
                height,
                maximized,
                iconified,
                null,
                null,
                null,
                null
        );
    }

    public WindowProfile(
            String windowId,
            boolean visible,
            int x,
            int y,
            int width,
            int height,
            boolean maximized,
            boolean iconified,
            Integer velocity,
            Integer angularVelocity,
            Integer robotWidth,
            Integer robotHeight
    ) {
        this.windowId = windowId;
        this.visible = visible;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.maximized = maximized;
        this.iconified = iconified;
        this.velocity = velocity;
        this.angularVelocity = angularVelocity;
        this.robotWidth = robotWidth;
        this.robotHeight = robotHeight;
    }

    public String getWindowId() {
        return windowId;
    }

    public boolean isVisible() {
        return visible;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isMaximized() {
        return maximized;
    }

    public boolean isIconified() {
        return iconified;
    }

    public Integer getVelocity() {
        return velocity;
    }

    public Integer getAngularVelocity() {
        return angularVelocity;
    }

    public Integer getRobotWidth() {
        return robotWidth;
    }

    public Integer getRobotHeight() {
        return robotHeight;
    }
}