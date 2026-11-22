package org.firstinspires.ftc.teamcode.aryaLIB.statemachine;

public interface State {
    void start();
    void run();
    boolean isFinished();
    String getName();
    State getNextState();
}
