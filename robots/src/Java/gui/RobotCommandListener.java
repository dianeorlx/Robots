package gui;

public interface RobotCommandListener {
    void onRobotCommand(double velocity, double angularVelocity);

    void onRobotStop();

    void onRobotSizeChanged(int width, int height);
}