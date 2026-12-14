package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@TeleOp(name="BasicTeleOp2", group="Linear OpMode")
public class BasicOmniOpMode_Linear2 extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors.
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;
    private DcMotor flywheel = null;
    private DcMotor intake = null;
    private CRServo stopper = null;
    private Servo flowerIntake = null;
    private Servo blockerPlate = null;
    private boolean flywheelEnabled = false;
    private boolean intakeEnabled = false;
    private boolean firing = false;
    private boolean flowerEnabled = false;
    private boolean blockerEnabled = false;
    private GoBildaPinpointDriver posSensor = null;
    private Pose2D startingPos = null;

    private int buttonPressed = 0;


    @Override
    public void runOpMode() {

        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, Constants.FLS_NAME);
        backLeftDrive = hardwareMap.get(DcMotor.class, Constants.BLS_NAME);
        frontRightDrive = hardwareMap.get(DcMotor.class, Constants.FRS_NAME);
        backRightDrive = hardwareMap.get(DcMotor.class, Constants.BRS_NAME);
        flywheel = hardwareMap.get(DcMotor.class, Constants.F_NAME);
        intake = hardwareMap.get(DcMotor.class, Constants.I_NAME);
        stopper = hardwareMap.get(CRServo.class, Constants.BS_NAME);
        flowerIntake = hardwareMap.get(Servo.class, Constants.FS_NAME);
        blockerPlate = hardwareMap.get(Servo.class, Constants.PS_NAME);
        posSensor = hardwareMap.get(GoBildaPinpointDriver.class, Constants.POS_NAME);

        startingPos = Constants.startingPos1;
        //pinpoint init stuff
        posSensor.setPosition(startingPos);
        posSensor.setOffsets(Constants.X_OFFSET, Constants.Y_OFFSET, DistanceUnit.CM);
        posSensor.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        posSensor.setEncoderDirections(Constants.XE_DIR, Constants.YE_DIR);

        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        blockerPlate.setDirection(Servo.Direction.REVERSE);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double max;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral =  gamepad1.left_stick_x;
            double yaw     =  gamepad1.right_stick_x * 0.6;
            telemetry.addData("axial",axial);
            telemetry.addData("lateral",lateral);
            telemetry.addData("yaw",yaw);
            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
            double frontLeftPower  = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower   = axial - lateral + yaw;
            double backRightPower  = axial + lateral - yaw;
            telemetry.addData("FL", frontLeftPower);
            telemetry.addData("FR", frontRightPower);
            telemetry.addData("BR", backRightPower);
            telemetry.addData("BL", backLeftPower);

            // Normalize the values so no wheel power exceeds 100%
            // This ensures that the robot maintains the desired motion.
            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower  /= max;
                frontRightPower /= max;
                backLeftPower   /= max;
                backRightPower  /= max;
            }


//            // Send calculated power to motors
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            if (gamepad1.xWasPressed()){switchFlower();}
            if (gamepad1.yWasPressed()){switchBlocker();}

            double flywheelPower = 0;
            double intakePower = 0;

            if (gamepad1.leftBumperWasPressed()){intakeEnabled = !intakeEnabled;}
            if (gamepad1.rightBumperWasPressed()){flywheelEnabled = !flywheelEnabled;}
            if (intakeEnabled) {
                intakePower = Constants.INTAKE_POWER;
            } else {
                intakePower = 0.0;
            }
            if (flywheelEnabled) {
                flywheelPower = Constants.FLYWHEEL_POWER;
            } else {
                flywheelPower = 0.0;
            }
            if (gamepad1.rightTriggerWasPressed()) {
                blockerPlate.setPosition(Constants.BLOCKER_UP);
                sleep(200);
            }
            if (gamepad1.right_trigger_pressed) {
                stopper.setPower(1);
            } else {
                stopper.setPower(0);
            }

            intake.setPower(intakePower);
            flywheel.setPower(flywheelPower);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Intake Enabled", intakeEnabled);
            telemetry.addData("Flywheel Enabled", flywheelEnabled);
            telemetry.addData("Flower Enabled", flowerEnabled);
            telemetry.addData("Flower Position", flowerIntake.getPosition());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.addData("PosX",posSensor.getPosX(DistanceUnit.CM));
            telemetry.addData("PosY", posSensor.getPosY(DistanceUnit.CM));
            telemetry.update();
        }
    }

    public void switchFlower() {
        if (flowerEnabled) {
            flowerIntake.setPosition(Constants.FLOWER_UP);
            flowerEnabled = false;
        } else {
            flowerIntake.setPosition(Constants.FLOWER_DOWN);
            flowerEnabled = true;
        }
    }
    public void switchBlocker() {
        if (blockerEnabled) {
            blockerPlate.setPosition(Constants.BLOCKER_UP);
            blockerEnabled = false;
        } else {
            blockerPlate.setPosition(Constants.BLOCKER_DOWN);
            blockerEnabled = true;
        }
    }
}

