package frc.robot;

import java.util.ArrayList;

import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.JoystickButton;
import frc.robot.Config.RobotType;
import frc.robot.commands.TestCmd;
//import frc.robot.commands.ZeroYawWooly;
import frc.robot.subsystems.Joysticks;
import frc.robot.commands.WoolyShooterCmd;
import frc.robot.commands.WoolyShooterCmd.ShooterMode;

/**
 * This class is the glue that binds the controls on the physical operator
 * interface to the commands and command groups that allow control of the robot.
 */
public class OI {

  static enum Action {
    PRESSED, RELEASED
  }

  private ArrayList<ButtonHandler> buttons = new ArrayList<ButtonHandler>();

  OI() {
    SmartDashboard.putData("TestTask", new TestCmd());
    if (Config.robotType == RobotType.Wooly) {
      WoolyOI();
    }
  }

  final public int defaultShot = 6;

  void WoolyOI() {
    Joystick op = Robot.joysticks.getOperatorPad();
    new ButtonHandler(op, 4, Action.PRESSED, new WoolyShooterCmd(ShooterMode.RESET, 5.0), "Shoot Short"); // Y
    new ButtonHandler(op, 3, Action.PRESSED, new WoolyShooterCmd(ShooterMode.RESET,8.0), "Shoot Long"); // X
    new ButtonHandler(op, 7, Action.PRESSED, new WoolyShooterCmd(ShooterMode.RETRACT_PUSHER), "Reset To Back"); // Back or Home Button
    new ButtonHandler(op, 6, Action.PRESSED, new WoolyShooterCmd(ShooterMode.SHOOT), "Shoot"); // Right bumper
    // new ButtonHandler(op, 8, Action.PRESSED, new
    // WoolyShooterCmd(ShooterMode.LOWER_SHOOTER), "Drop Shooter");
    // new ButtonHandler(op, 7, Action.PRESSED, new
    // WoolyShooterCmd(ShooterMode.RAISE_SHOOTER), "Lift SHooter");
    new ButtonHandler(op, 1, Action.PRESSED, new WoolyShooterCmd(ShooterMode.TOGGLE_ARMS), "Toggle Arms"); // A
    new ButtonHandler(op, 2, Action.PRESSED, new WoolyShooterCmd(ShooterMode.TOGGLE_BALL_PICKUP), "Toggle Ball Pickup"); // B
    SmartDashboard.putData("Retract PUSHER", new WoolyShooterCmd(ShooterMode.RETRACT_PUSHER));
  }

  // Left Joy actions
  public boolean driveStraightPressed() {
    if ((Robot.driveJoy)) {
      return Joysticks.leftJoy.getTriggerPressed();
    }
    if (Joysticks.driver != null)
      return Joysticks.driver.getRawButtonPressed(5);
    if (Joysticks.leftJoy == null)
      return Joysticks.operator.getRawButtonPressed(5);
    return Joysticks.leftJoy.getTriggerPressed();
  }

  public boolean driveStraightReleased() {
    if (Robot.driveJoy) {
      return Joysticks.leftJoy.getTriggerReleased();
    }
    if (Joysticks.driver != null)
      return Joysticks.driver.getRawButtonReleased(5);
    if (Joysticks.leftJoy == null)
      return Joysticks.operator.getRawButtonReleased(5);
    return Joysticks.leftJoy.getTriggerReleased();
  }

  public double driveStraightSpeed() {
    if (Robot.driveJoy) {
      return (Joysticks.rightJoy.getY() + Joysticks.leftJoy.getY()) / 2;
    }
    if (Joysticks.driver != null) {
      return (Joysticks.driver.getRawAxis(5) + Joysticks.driver.getRawAxis(1)) / 2;
    }
    if (Joysticks.leftJoy == null)
      return (Joysticks.operator.getRawAxis(5) + Joysticks.operator.getRawAxis(1)) / 1.0;
    return (Joysticks.rightJoy.getY() + Joysticks.leftJoy.getY()) / 2;
  }

  public double leftJoySpeed() {
    if (Robot.driveJoy) {
      return -Joysticks.leftJoy.getY();
    }
    if (Joysticks.driver != null) {
      return -Joysticks.driver.getRawAxis(1);
    }
    if (Joysticks.rightJoy == null)
      return -Joysticks.operator.getRawAxis(1);
    return -Joysticks.leftJoy.getY();
  }

  // Right Joy Actions

  public double rightJoySpeed() {
    if (Robot.driveJoy) {
      return -Joysticks.rightJoy.getY();
    }
    if (Joysticks.driver != null) {
      return -Joysticks.driver.getRawAxis(5);
    }
    if (Joysticks.rightJoy == null)
      return -Joysticks.operator.getRawAxis(5);
    return -Joysticks.rightJoy.getY();
  }

  public boolean ballTrackActive() {
    return Joysticks.rightJoy.getRawButton(2);
  }

  // Operator actions
  public boolean clearStickyAndLogCurrents() {
    return Joysticks.operator.getRawButtonPressed(9);
  }

  public boolean turboMode() {
    if (Joysticks.leftJoy == null)
      return false;
    return Joysticks.leftJoy.getPOV() == 0;
  }

  class ButtonHandler {
    int port;
    Joystick joystick;
    int buttonNumber;
    Action act;
    String name;

    private ButtonHandler(Joystick joystick, int buttonNumber, Action act, Command cmd, String name) {
      if (joystick == null)
        return;
      this.joystick = joystick;
      this.buttonNumber = buttonNumber;
      this.act = act;
      this.name = name;
      port = joystick.getPort();
      buttons.add(this);
      JoystickButton button = new JoystickButton(joystick, buttonNumber);
      if (act == Action.PRESSED)
        //button.whenPressed(cmd);
        button.onTrue(cmd);
      if (act == Action.RELEASED)
        button.onFalse(cmd);
    }

    String getData() {
      return "Button:" + name + " Port:" + port + " Button:" + buttonNumber + " Action:" + act;
    }
  }
}