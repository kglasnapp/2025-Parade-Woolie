package frc.robot.commands;

import static frc.robot.utilities.Util.logf;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

public class WoolyShooterCmd extends Command {

    public enum ShooterMode {
        STOP_ALL, RETRACT_PUSHER, GRAB_BALL, SHOOT, RAISE_SHOOTER, LOWER_SHOOTER,
        TOGGLE_ARMS, TOGGLE_BALL_PICKUP, RESET
    };

    private ShooterMode mode = ShooterMode.STOP_ALL;

    enum State {
        IDLE, WAIT_FOR_SHOOT_READY, WAIT_FOR_SHOOT_COMPLETE, WAIT_FOR_AT_POSITION, RUMBLE
    };

    private State state = State.IDLE;
    private int delay = 0; // used to do timing for error time out
    private int overallDelay = 500;

    private double data = 0; // Input data received type of data depends on the mode

    public WoolyShooterCmd(ShooterMode mode) {
        // Use requires() here to declare subsystem dependencies
        // addRequirements(Robot.intake);
        this.mode = mode;
    }

    // For mode == SET_SHOOTER_SPEED data is the speed for the shooter -1 to + 1
    public WoolyShooterCmd(ShooterMode mode, double data) {
        // Use requires() here to declare subsystem dependencies
        // addRequirements(Robot.intake);
        this.mode = mode;
        this.data = data;
    }

    // Called when the command is initially scheduled.
    @Override
    public void initialize() {
        if (Robot.shooter == null) {
            logf("!!!!! Shooter not defined\n");
            return; // If no shooter return
        }
        logf("Shooter mode:%s data:%.2f\n", mode, data);
        overallDelay = 500;
        switch (mode) {
            case STOP_ALL:
                break;
            case GRAB_BALL:
                Robot.shooter.armsIn();
                break;
            case RETRACT_PUSHER:
                state = State.WAIT_FOR_SHOOT_READY;
                Robot.shooter.pusherSolenoidRelease(); // Unlatch the seat belt
                Robot.shooter.setDesiredDistance(Robot.config.pullAtZero);
                delay = 20;
                break;
            case SHOOT:
                if (!Robot.shooter.shootReady) {
                    logf("Shooter not ready\n");
                    state = State.RUMBLE;
                    delay = 3;
                    break;
                }
                // Do the shoot
                Robot.shooter.pusherSolenoidShoot();
                Robot.shooter.ballPickupUp();
                state = State.WAIT_FOR_SHOOT_COMPLETE;
                delay = 10;
                break;
            case RAISE_SHOOTER:
                Robot.shooter.setShooterTiltAngle(60);
                break;
            case LOWER_SHOOTER:
                Robot.shooter.setShooterTiltAngle(0);
                break;
            case TOGGLE_ARMS:
                Robot.shooter.toggleArms();
                break;
            case TOGGLE_BALL_PICKUP:
                Robot.shooter.toggleBallPickup();
                break;
            case RESET:
                if (Robot.shooter.ballIndicator.get()) {
                    delay = 100;
                    state = State.RUMBLE;
                    Robot.joysticks.setLeftRumble(1);
                    Robot.joysticks.setRightRumble(1);
                    logf("No Ball in Shooter so Rumble\n");
                    break;
                }
                Robot.shooter.ballPickupUp();
                Robot.shooter.setDesiredDistance(data);
                state = State.WAIT_FOR_AT_POSITION;
                // Can delay a bit longer due to the fact that we look at inches for shooting
                delay = 400;// delay was origionally 200
                break;

        }
    }

    // Called every time the scheduler runs while the command is scheduled.
    @Override
    public void execute() {
    }

    // Called once the command ends or is interrupted.
    @Override
    public void end(boolean interrupted) {
        logf("Shoot sequence ended state:%s overAllDelay:%d shoot ready:%b\n", state, overallDelay,
                Robot.shooter.shootReady);
        state = State.IDLE;
        if (Robot.compressor != null)
            Robot.compressor.restart();
    }

    // Returns true when the command should end.
    @Override
    public boolean isFinished() {
        switch (state) {
            case IDLE:
                return true;
            case WAIT_FOR_SHOOT_READY:
                delay--;
                if (delay < 0) {
                    Robot.shooter.shootReady = true;
                    logf("Shoot ready\n");
                    return true;
                }
                return false;
            case WAIT_FOR_SHOOT_COMPLETE:
                delay--;
                if (delay < 0) {
                    Robot.shooter.shootReady = false;
                    state = State.WAIT_FOR_SHOOT_READY;
                    Robot.shooter.pusherSolenoidRelease(); // Unlatch the seat belt
                    Robot.shooter.setDesiredDistance(Robot.config.pullAtZero);
                    Robot.shooter.ballPickupDown();
                    Robot.shooter.armsOut();
                    delay = 50;
                    return false;
                } else {
                    return false;
                }
            case RUMBLE:
                delay--;
                if (delay < 0) {
                    Robot.joysticks.setLeftRumble(0);
                    Robot.joysticks.setRightRumble(0);
                    logf("Rumble off\n");
                    return true;
                }
                return false;
            case WAIT_FOR_AT_POSITION:
                delay--;
                if (delay == 150) {
                    Robot.shooter.openArms();
                }
                if (delay < 0) {
                    Robot.shooter.pusherSolenoidShoot();
                    state = State.WAIT_FOR_SHOOT_COMPLETE;
                    delay = 10;
                }
                double inches = Robot.shooter.getStringEncoderInches();
                if (inches > data) {
                    Robot.shooter.pusherSolenoidShoot();
                    state = State.WAIT_FOR_SHOOT_COMPLETE;
                    delay = 10;
                }
                logf("Car distance:%.3f volts:%.3f requested:%.3f\n", inches,
                        Robot.shooter.getStringEncoder(), data);
                return false;
        }
        return true;
    }
}
