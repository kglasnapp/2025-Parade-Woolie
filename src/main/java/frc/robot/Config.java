package frc.robot;

import static frc.robot.utilities.Util.logf;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

import edu.wpi.first.wpilibj.PneumaticsModuleType;

public class Config {

    // Default parameters should defaults for the competition Robot

    public enum RobotType {
        Wooly, Competition, MiniSRX
    };

    // Type of Robot
    public static RobotType robotType = RobotType.Wooly;

    // Pneumatic Control Modules Parameters
    public int pcmHubID = 1;

    // Vision Parameters
    public boolean LimeLight = false;
    public boolean ledRing = false;

    public enum DriveType {
        None, Tank, OperatorTank,
    };

    // Drive Parameters
    public int driveRight = 2;
    public int driveLeft = 3;
    public int driveRightFollow = 4;
    public int driveLeftFollow = 5;
    public DriveType driveType = DriveType.OperatorTank;
    public boolean invertDrivetrain = false;
    public double driveTicksPerInch = 987;
    public boolean defaultBrakeMode = true;
    public double wheelBase = 15.5; // Wheel base for mini
    public double wheelDiameter = 6.0; // Wheel diameter for MINI
    public double driveTicksPerRevolution = 2000; // Value for mini
    public double throttleRate = 1.5; // for the throttle power curve
    public boolean showMotorData = false;
    public double rampUp = .05;
    public double rampUpTurbo = .05;
    public double rampDown = .05;
    public double rampDownTurbo = .05;
    public double speedFactor = .5;
    public double initialPoseX = -45;
    public double initialPoseY = -81;
    public double initalPoseAngle = Math.toDegrees(Math.atan2(initialPoseY, initialPoseX));

    // Miscellaneous Parameter
    public boolean ultraSonicDistance = true;
    public boolean ultra1030Front = false;
    public boolean ultra1030Rear = false;
    public int kTimeoutMs = 30; // default timeout used for messages to the SRX
    public boolean enableCompressor = true;
    public boolean cameraServer = true;
    public boolean joysticksEnabled = true;
    public boolean operatorPadEnabled = true;
    public boolean driverPadEnabled = false;
    public boolean neoPixelsActive = false;
    public double deadZone = 0.085;
    public boolean powerHubToDashBoard = false;
    public int blinkerChannel = 13;
    public boolean ColorSensor = false;
    public PneumaticsModuleType pneumaticType = PneumaticsModuleType.CTREPCM;

    // Shooter parameters
    public boolean shooter = true;
    public boolean shooterVelocityPID = true;
    public int shooterPullID = 6;
    public int shooterTiltID = 14;
    public int ballPickupID = 7;

    public double ShooterSpeedLow = .2;
    public double ShooterSpeedMedium = .3;
    public double ShooterSpeedHigh = 1;

    public double pullAtZero = .36; // Was .36 
    public double pullAtMax = 3;

    public int ballLiftDelay = 20;
    public double beaterBarSpeed = 0.75; // Changed from .85 used at WPB, 0.75
    public double intakeSpeed = 0.5; // Changed from 0.6 bc wheels pushing up due to speed
    public double intakeSpeedShooting = 0.9;

    // Misc parameters
    public boolean lidar = false;
    public boolean pigeon = false;
    public boolean BNO055Connected = false;
    public boolean PowerDistributionHub = true;
    public boolean PneumaticHUB = false;
    public boolean PhotonVision = true;
    public boolean ShowOnSmart = false;
    public boolean BlinkTarget = false;

    // Shoot Command parameters
    public final boolean Vision = false;

    Config() {
        logf("Start of Robot Config for %s\n", robotType);
        switch (robotType) {
            case Wooly:
                pneumaticType = PneumaticsModuleType.CTREPCM;
                invertDrivetrain = true;
                ultraSonicDistance = false;
                cameraServer = false;
                initialPoseX = 0;
                initialPoseY = 0;
                joysticksEnabled = false;
                PhotonVision = false;
                PneumaticHUB = false;
                ultraSonicDistance = false;
                if (isMini()) {
                    logf("Set configuration for Mr. Keith Mini\n");
                    //enableCompressor = false;
                }
                break;
            case Competition:
                break;
            case MiniSRX:
                break;

        }
    }

    public RobotType getRobotType() {
        return robotType;
    }

    public boolean isMini() {
        String fileName = "/home/lvuser/deploy/mini.txt";
        File fin = new File(fileName);
        return fin.exists();
    }

    public boolean isMiniSibling() {
        String fileName = "/home/lvuser/deploy/miniSibling.txt";
        File fin = new File(fileName);
        return fin.exists();
    }

    void readConfig() {
        String fileName = "/home/lvuser/deploy/parameters.txt";
        File fin = new File(fileName);
        if (!fin.exists()) {
            logf("File %s not found default values assumed", fileName);
            return;
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(fin));
            String line = null;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.startsWith("#")) {
                    String[] ar = line.split("=");
                    if (ar.length >= 2) {
                        String value = ar[1].trim();
                        if (value.contains("#")) {
                            value = value.split("#")[0].trim();
                        }
                        setVariable(ar[0].trim(), value);
                    }
                }
            }
            br.close();
        } catch (FileNotFoundException ex) {
            logf("Unable to open file: %s\n", fin.getName());
        } catch (IOException ex) {
            logf("Error reading file: %s\n", fin.getName());
        }
    }

    boolean setVariable(String variable, String value) {
        try {
            switch (variable.toLowerCase()) {
                case "robottype":
                    robotType = RobotType.valueOf(value);
                    break;
                default:
                    logf("???? Warning Variable:%s not found in parms.txt file\n", variable);
                    return false;
            }
        } catch (Exception ex) {
            logf("Unable to convert %s with a value of %s\n", variable, value);
            return false;
        }
        logf("Variable:%s value:%s\n", variable, value);
        return true;
    }
}