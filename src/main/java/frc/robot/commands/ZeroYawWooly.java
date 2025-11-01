/*----------------------------------------------------------------------------*/
/* Copyright (c) 2017-2018 FIRST. All Rights Reserved.                        */
/* Open Source Software - may be modified and shared by FRC teams. The code   */
/* must be accompanied by the FIRST BSD license file in the root directory of */
/* the project.                                                               */
/*----------------------------------------------------------------------------*/

package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
//import static frc.robot.utilities.Util.logf;
import frc.robot.Robot;
import static frc.robot.utilities.Util.logf;

public class ZeroYawWooly extends Command {

    public ZeroYawWooly() {
        // Use requires() here to declare subsystem dependencies
    }

    // Called just before this Command runs the first time
    @Override
    public void initialize() {
        if (Robot.yawNavX != null) {
            Robot.yawNavX.zeroYaw();
        }
    }

    // Called repeatedly when this Command is scheduled to run
    @Override
    public void execute() {
    }

    // Make this return true when this Command no longer needs to run execute()
    @Override
    public boolean isFinished() {
        logf("Zero Yaw and Position yaw:%.2f\n", Robot.yaw ) ;
        return true;
    }

    // Called once after isFinished returns true
    @Override
    public void end(boolean interrupted) {
    }
}
