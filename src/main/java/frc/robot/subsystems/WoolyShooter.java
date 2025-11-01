package frc.robot.subsystems;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;

import static frc.robot.utilities.Util.logf;

import com.ctre.phoenix.motorcontrol.FeedbackDevice;

import edu.wpi.first.wpilibj.AnalogInput;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.motorcontrol.Jaguar;

public class WoolyShooter extends SubsystemBase {
  private Jaguar shooterPullMotor;
  private Jaguar ballPickupMotor;
  private MotorSRX shooterTiltMotor;
  private double lastAngle = 0;
  private int lastPOV = -1;
  private MySolenoidPCM shooterHolder;
  private MySolenoidPCM ballArmsGiant;
  private MySolenoidPCM ballPickup;
  private double shooterTicksPerDegree = 8000;
  private AnalogInput stringEncoder;
  private PID tiltPID;
  private boolean shooterTiltHomed = false;
  public boolean ballPickupState = false;

  // Current threshold to trigger current limit
  private int kPeakCurrentAmps = 40;
  // Duration after current exceed Peak Current to trigger current limit
  private int kPeakTimeMs = 50;
  // Current to mantain once current limit has been triggered
  private int kContinCurrentAmps = 20;
  private double desiredPosition;
  public boolean shootReady = false;
  public boolean usingJoyForTilt = false;
  public DigitalInput ballIndicator = new DigitalInput(0);

  public WoolyShooter() {

    shooterPullMotor = new Jaguar(Robot.config.shooterPullID);

    ballPickupMotor = new Jaguar(Robot.config.ballPickupID);

    shooterTiltMotor = new MotorSRX("Shooter Tilt", Robot.config.shooterTiltID, -1, true);
    // shooterTiltMotor = new MotorSRX("Shooter Tilt", 11, -1, true);
    shooterTiltMotor.setBrakeMode(true);

    shooterTiltMotor.enableLimitSwitch(true, true);
    shooterTiltMotor.zeroEncoder();
    shooterTiltMotor.setInverted(true);
    shooterTiltMotor.setSensorPhase(false);
    shooterTiltMotor.setSpeed(0);
    tiltPID = new PID("ShooterTilt", 0.5, 0, 0, 0, 0, -.7, .7, false); // Setup pidm was .3 for P
    // tiltPID = new PID("ShooterTilt", 0.003, 0, 0, 0, 0, -.5, .5, true); // Setup
    // pid
    shooterTiltMotor.setPositionPID(tiltPID, FeedbackDevice.QuadEncoder); // set pid for SRX
    // shooterTiltMotor.setCurrentLimit(kPeakCurrentAmps, kContinCurrentAmps,
    // kPeakTimeMs);
    // shooterTiltMotor.setCurrentLimit(30, 20, 1000);
    // shooterTiltMotor.setPos(0);

    // Define the solenoids for the pneumatics
    // 0,1 -- Ball Holder -- Giant Arms
    // 2,3 -- Ball Pickup Grab -- Small Wheeled Ball Pickup / Holder
    // 4,5 -- Shooter Hold -- Seat belt release mechcanism
    ballArmsGiant = new MySolenoidPCM("Pusher Lock", 1, 0, 1, true);
    ballPickup = new MySolenoidPCM("Ball Pickup", 1, 2, 3, true);
    shooterHolder = new MySolenoidPCM("Pusher Rel", 1, 4, 5, true);

    ballPickupMotor.set(0); // Shut down ball Pickup / Hold motor
    ballPickup.pulseA(); // Open ball pickup pneumatic

    shooterHolder.pulseA(); // Close the shooter holder solenoid

    shooterPullMotor.set(0); // Turn off the shooter pull motor
    stringEncoder = new AnalogInput(0);
    desiredPosition = Robot.config.pullAtZero;
    logf("Wooly shooter is setup\n");
  }

  @Override
  // This method will be called once per scheduler run every 20 milli seconds or
  // 50 times per second
  public void periodic() {
    if (!shooterTiltHomed) {
      shooterTiltMotor.setSpeed(.5); // Positive is down
    }
    if (Robot.count == 10) {
      shooterHolder.pulseA(); // pneumatic not engaged
    }

    if (!ballIndicator.get()) {
      ballArmsGiant.pulseA();
      setSpeedBallHold(0.0);
    }

    // Add logic to test out the shooter tilt function
    double tiltSpeed = Joysticks.operator.getRawAxis(0);
    if (Math.abs(tiltSpeed) > 0.1) {
      logf("Adjust Tilt Speed:%.2f\n", tiltSpeed);
      shooterTiltMotor.setSpeed(tiltSpeed);
      usingJoyForTilt = true;
    } else {
      if (usingJoyForTilt) {
        shooterTiltMotor.setSpeed(0);
        logf("Turn off tilt motor\n");
        usingJoyForTilt = false;
      }
    }

    int operatorPOV = Joysticks.operator.getPOV();
    // Set shooter tilt based upon operator POV
    // Set shooter tilt based upon operator POV
    if (operatorPOV >= 0 && Robot.config.shooterVelocityPID && lastPOV != operatorPOV) {
      double[] shootAngle = { 5, 15, 25, 35 };
      double newAngle = shootAngle[operatorPOV / 90];
      setShooterTiltAngle(newAngle);
    }
    if (Robot.count % 500 == 200 && getShooterTiltAngle() > 0) {
      logf("Shooter angle:%.2f req:%.2f\n", getShooterTiltAngle(), lastAngle);
    }
    double joy = Joysticks.operator.getRawAxis(2);
    if (joy > .1) {
      desiredPosition = joy * 2.5 + .5;
    }
    double stringEnc = getStringEncoder();
    double shootDelta = stringEnc - desiredPosition;
    double speed = 0;
    // TODO Test with higher speed 
    if (shootDelta > .2) {
      speed = .95;
    }

    if (shootDelta < -.2) {
      speed = -.95;
    }

    if (stringEnc > Robot.config.pullAtZero || stringEnc < Robot.config.pullAtMax) {
      shooterPullMotor.set(speed);
    } else {
      shooterPullMotor.set(0);
    }
    // if (Robot.count % 5 == 0) {
    // lastStringEncoder = getStringEncoder();
    // }
    boolean forwardLimit = shooterTiltMotor.getForwardLimitSwitch();
    boolean reverseLimit = shooterTiltMotor.getReverseLimitSwitch();
    if (forwardLimit) {
      shooterTiltMotor.zeroEncoder();
      shooterTiltHomed = true;
      // shooterTiltMotor.stopMotor();
    }
    if (Robot.count % 15 == 5 || Robot.countDisabled % 15 == 0) {
      SmartDashboard.putNumber("Desired", desiredPosition);
      SmartDashboard.putNumber("Tilt Enc", shooterTiltMotor.getPos());
      SmartDashboard.putNumber("Tilt Angle", getShooterTiltAngle());
      SmartDashboard.putNumber("Tilt Error", shooterTiltMotor.getError());
      SmartDashboard.putNumber("Tilt Current", shooterTiltMotor.getMotorCurrent());
      SmartDashboard.putBoolean("Tilt Homed", shooterTiltHomed);
      SmartDashboard.putBoolean("Ball Present", !ballIndicator.get());
    }
    if (Robot.count % 15 == 10 || Robot.countDisabled % 15 == 5) {
      SmartDashboard.putBoolean("Tilt For Limit", forwardLimit);
      SmartDashboard.putBoolean("Tilt Rev Limit", reverseLimit);
      SmartDashboard.putNumber("Shoot Delta", shootDelta);
      SmartDashboard.putNumber("Inches", getStringEncoderInches());
      SmartDashboard.putNumber("String Enc", getStringEncoder());
      SmartDashboard.putNumber("Motor Volt", shooterTiltMotor.getMotorVoltage());
    }
  }

  public void setShooterTiltAngle(double angle) {
    if (lastAngle == angle) {
      return;
    }
    double ticks = -angle * shooterTicksPerDegree;
    logf("New Shooter angle:%.2f last:%.2f ticks:%.2f\n", angle, lastAngle, ticks);
    shooterTiltMotor.setPos(ticks);
    lastAngle = angle;
  }

  public boolean isPusherRetracted() {
    double volts = getStringEncoder();
    if (volts < 0.05) {
      return true;
    } else {
      return false;
    }
  }

  public void openArms() {
    ballArmsGiant.pulseB();
  }

  public void setDesiredDistance(double distance) {
    logf("Set distance to:%.2f\n", distance);
    desiredPosition = distance;
  };

  public double getBatteryVoltage() {
    return shooterTiltMotor.getBatteryVoltage();
  }

  public double getShooterTiltAngle() {
    return shooterTiltMotor.getPos() / shooterTicksPerDegree;
  }

  public void stopTiltMotor() {
    shooterTiltMotor.stopMotor();
  }

  public void pusherSolenoidRelease() {
    shooterHolder.pulseA();
  }

  public void pusherSolenoidShoot() {
    shooterHolder.pulseB();
  }

  public void toggleShooterHold() {
    shooterHolder.toggle();
  }

  public void setSpeedBallHold(double speed) {
    ballPickupMotor.set(speed);
  }

  public void armsIn() {
    ballArmsGiant.pulseA();
  }

  public void armsOut() {
    ballArmsGiant.pulseB();
  }

  public void toggleArms() {
    ballArmsGiant.toggle();
  }

  public double getStringEncoder() {
    return stringEncoder.getVoltage();
  }

  public double getStringEncoderInches() {
    double volts = getStringEncoder();
    return 5.42 * volts - 2.44;
  }

  public void toggleBallPickup() {
    if (ballPickupState) {
      ballPickupState = false;
      setSpeedBallHold(0.6);
      ballPickup.pulseA();
    } else {
      ballPickupState = true;
      setSpeedBallHold(0);
      ballPickup.pulseB();
    }
  }

  public void ballPickupUp() {
    logf("Ball Pickup Up\n");
    ballPickupState = true;
    setSpeedBallHold(0);
    ballPickup.pulseB();
  }

  public void ballPickupDown() {
    logf("Ball Pickup Down\n");
    ballPickupState = false;
    setSpeedBallHold(0.6);
    ballPickup.pulseA();
  }
}