package org.firstinspires.ftc.teamcode;/* Copyright (c) 2021 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * This file contains an example of a Linear "OpMode".
 * An OpMode is a 'program' that runs in either the autonomous or the teleop period of an FTC match.
 * The names of OpModes appear on the menu of the FTC Driver Station.
 * When a selection is made from the menu, the corresponding OpMode is executed.
 *
 * This particular OpMode illustrates driving a 4-motor Omni-Directional (or Holonomic) robot.
 * This code will work with either a Mecanum-Drive or an X-Drive train.
 * Both of these drives are illustrated at https://gm0.org/en/latest/docs/robot-design/drivetrains/holonomic.html
 * Note that a Mecanum drive must display an X roller-pattern when viewed from above.
 *
 * Also note that it is critical to set the correct rotation direction for each motor.  See details below.
 *
 * Holonomic drives provide the ability for the robot to move in three axes (directions) simultaneously.
 * Each motion axis is controlled by one Joystick axis.
 *
 * 1) Axial:    Driving forward and backward               Left-joystick Forward/Backward
 * 2) Lateral:  Strafing right and left                     Left-joystick Right and Left
 * 3) Yaw:      Rotating Clockwise and counter clockwise    Right-joystick Right and Left
 *
 * This code is written assuming that the right-side motors need to be reversed for the robot to drive forward.
 * When you first test your robot, if it moves backward when you push the left stick forward, then you must flip
 * the direction of all 4 motors (see code below).
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@TeleOp(name="SpeedTuning", group="Linear OpMode")
public class TuningSpeeds extends LinearOpMode {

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
    private double flowerpos = 0.0;
    private double blockerpos = 0.0;

    @Override
    public void runOpMode() {

        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, Constants.FLI_NAME);
        backLeftDrive = hardwareMap.get(DcMotor.class, Constants.BLI_NAME);
        frontRightDrive = hardwareMap.get(DcMotor.class, Constants.FRI_NAME);
        backRightDrive = hardwareMap.get(DcMotor.class, Constants.BRI_NAME);
        flywheel = hardwareMap.get(DcMotor.class, Constants.F_NAME);
        intake = hardwareMap.get(DcMotor.class, Constants.I_NAME);
        stopper = hardwareMap.get(CRServo.class, Constants.BS_NAME);
        flowerIntake = hardwareMap.get(Servo.class, Constants.FS_NAME);
        blockerPlate = hardwareMap.get(Servo.class, Constants.PS_NAME);


        // ########################################################################################
        // !!!            IMPORTANT Drive Information. Test your motor directions.            !!!!!
        // ########################################################################################
        // Most robots need the motors on one side to be reversed to drive forward.
        // The motor reversals shown here are for a "direct drive" robot (the wheels turn the same direction as the motor shaft)
        // If your robot has additional gear reductions or uses a right-angled drive, it's important to ensure
        // that your motors are turning in the correct direction.  So, start out with the reversals here, BUT
        // when you first test your robot, push the left joystick forward and observe the direction the wheels turn.
        // Reverse the direction (flip FORWARD <-> REVERSE ) of any wheel that runs backward
        // Keep testing until ALL the wheels move the robot forward when you push the left joystick forward.
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        flywheel.setDirection(DcMotor.Direction.REVERSE);
        blockerPlate.setDirection(Servo.Direction.REVERSE);
        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();
        double flywheelOnPower = 0;
        double intakeOnPower = 0;
        int tuning = 0;

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double max;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral = gamepad1.left_stick_x;
            double yaw = gamepad1.right_stick_x * 0.6;
            telemetry.addData("axial", axial);
            telemetry.addData("lateral", lateral);
            telemetry.addData("yaw", yaw);
            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
            double frontLeftPower = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower = axial - lateral + yaw;
            double backRightPower = axial + lateral - yaw;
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
                frontLeftPower /= max;
                frontRightPower /= max;
                backLeftPower /= max;
                backRightPower /= max;
            }
//            frontLeftPower  = gamepad1.x ? 1.0 : 0.0;  // X gamepad
//            backLeftPower   = gamepad1.a ? 1.0 : 0.0;  // A gamepad
//            frontRightPower = gamepad1.y ? 1.0 : 0.0;  // Y gamepad
//            backRightPower  = gamepad1.b ? 1.0 : 0.0;  // B gamepad

//            // Send calculated power to motors
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);
//            frontLeftDrive.setPower(0.5);
//            frontRightDrive.setPower(-0.5);
//            backLeftDrive.setPower(0.5);
//            backRightDrive.setPower(-0.5);
            if (gamepad1.xWasPressed()) {
                switchFlower();
            }

            double flywheelPower = 0;
            double intakePower = 0;

            if(gamepad1.dpadRightWasPressed()){tuning += 1;}
            if(gamepad1.dpadLeftWasPressed()){tuning -= 1;}


            if (gamepad1.leftTriggerWasPressed()) {
                intakeEnabled = !intakeEnabled;
            }
            if (gamepad1.rightTriggerWasPressed()) {
                flywheelEnabled = !flywheelEnabled;
            }
            if (tuning == 0){
                if (gamepad1.dpadDownWasPressed()) {
                    flywheelOnPower -= 0.05;
                }
                if (gamepad1.dpadUpWasPressed()) {
                    flywheelOnPower += 0.05;
                }

            }else if (tuning == 1) {
                if (gamepad1.dpadDownWasPressed()) {
                    intakeOnPower -= 0.05;
                }
                if (gamepad1.dpadUpWasPressed()) {
                    intakeOnPower += 0.05;
                }
            }else if (tuning == 2) {
                if (gamepad1.dpadDownWasPressed()) {
                    flowerpos -= 0.1;
                }
                if (gamepad1.dpadUpWasPressed()) {
                    flowerpos += 0.1;
                }
            }else if (tuning == 3) {
                if (gamepad1.dpadDownWasPressed()) {
                    blockerpos -= 0.05;
                }
                if (gamepad1.dpadUpWasPressed()) {
                    blockerpos += 0.05;
                }
            }
            if (intakeEnabled) {
                intakePower = intakeOnPower;
            } else {
                intakePower = 0.0;
            }
            if (flywheelEnabled) {
                flywheelPower = flywheelOnPower;
            } else {
                flywheelPower = 0.0;
            }

            if (gamepad1.x){stopper.setPower(1);}else{stopper.setPower(0);}

            flowerIntake.setPosition(flowerpos);
            blockerPlate.setPosition(blockerpos);
            intake.setPower(intakePower);
            flywheel.setPower(flywheelPower);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Tuning", tuning);
            telemetry.addData("Intake Enabled", intakeEnabled);
            telemetry.addData("Intake Speed", intakeOnPower);
            telemetry.addData("Flywheel Enabled", flywheelEnabled);
            telemetry.addData("Flywheel Speed", flywheelOnPower);
            telemetry.addData("Flower Enabled", flowerEnabled);
            telemetry.addData("Flower Position", flowerIntake.getPosition());
            telemetry.addData("Blocker Position", blockerPlate.getPosition());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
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
}

