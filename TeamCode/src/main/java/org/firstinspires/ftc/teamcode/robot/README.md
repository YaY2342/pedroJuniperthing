# Robot state machine

`Robot.java` coordinates the intake, flower intake, transfer, PTO, flywheel, blocker, turret, and Pedro drive follower. It runs from the OpMode loop and does not block while waiting for shot timing.

| State | Mechanism behavior |
| --- | --- |
| Waiting for start | Autonomous init raises the intake, retracts the flower, closes the blocker, disengages the PTO, and stops the motors. TeleOp init leaves the hardware positions alone. |
| Rest | Intake up, flower retracted, PTO disengaged, blocker closed, and transfer at `0.3`. |
| Intaking | Intake down, intake motor running forward, flower retracted, PTO disengaged, and transfer at `0.3`. |
| Flowertake | Same as intaking, with the flower deployed. |
| Rejecting | Intake up, intake motor reversed, PTO disengaged, and transfer at `-1.0`. |
| Timed or manual prep | Intake up, feed motors stopped, PTO engaged, blocker open, and flywheel spinning at the requested velocity. |
| Shooting | Intake and transfer feed at their calibrated shooting powers. The robot returns to rest when the shooting duration elapses. |
| Stopped | Mechanism motors stop, the intake and flower retract, the blocker closes, the PTO disengages, and the follower receives a zero drive command. |

## Connect an OpMode

1. Map the motors and servos using the robot's hardware configuration. Configure the motor directions and construct `Robot` with those devices and the Pedro `Follower`.
2. Call `robot.init(false)` for Autonomous or `robot.init(true)` for TeleOp. Call `robot.start()` when the match starts.
3. Send drive or path commands through `robot.getDrive()`. Call `robot.update()` once per active loop. It advances the shot timer and updates the follower.
4. From rest, call `intake()`, `reject()`, or a shot prep method. Call `flowertake()` while intaking and `intake()` to retract the flower while continuing to collect. Call `rest()` to exit a mechanism state early.
5. Call `stop()` when the OpMode ends.

## Shooting and calibration

- `prepareTimedShot(velocity, prepMs, shootingMs)` starts feeding automatically once the prep delay elapses. `prepareManualShot(...)` waits for a `shoot()` call made after that delay. An earlier call is ignored.
- Flywheel velocity is in encoder ticks per second. Prep and shooting durations are in milliseconds.
- The fixed transfer powers from the sketch live in `RobotConstants.transfer`. The constructor still takes the intake and shooting motor powers and each servo's calibrated endpoints. Active means pivot down, flower deployed, PTO engaged, or blocker open.
- For turret servos, supply the calibrated aiming endpoints in the same logical order. `aimTurret(0.0)` selects the first endpoint, `aimTurret(1.0)` selects the second, and intermediate values interpolate between them.

An OpMode still needs to provide the hardware mappings and calibration values.
