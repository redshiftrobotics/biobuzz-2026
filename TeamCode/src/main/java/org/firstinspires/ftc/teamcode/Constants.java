package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Constants {
    public static final double FLYWHEEL_POWER = -0.575;
    public static final double INTAKE_POWER = 1.0;
    public static final int STOPPER_DELAY = 750;

    public static final PIDConstant DRIVE_PID = new PIDConstant(1,0,0.1);
    public static final double TICKS_PER_REV = 537.6;
    public static final double WHEEL_DIA = 32;
    public static final double WHEEL_CIRCUMFERENCE = WHEEL_DIA*Math.PI;
    public static final double CM_PER_TICK = WHEEL_CIRCUMFERENCE * TICKS_PER_REV / 10;
    public static final double PID_MAX_SPEED = 0.25;
    public static final double FLOWER_UP = 0.0;
    public static final double FLOWER_DOWN = 0.18;
    public static final double BLOCKER_UP = 0.05;
    public static final double BLOCKER_DOWN = 0.0;
    public static final double X_OFFSET = 17.0;
    public static final double Y_OFFSET = 17.0;
    public static final GoBildaPinpointDriver.EncoderDirection XE_DIR = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    public static final GoBildaPinpointDriver.EncoderDirection YE_DIR = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    public static final Pose2D startingPos1 = new Pose2D(DistanceUnit.CM, 0, 0, AngleUnit.DEGREES, 0);
    public static final String FRI_NAME = "D0";
    public static final String FLI_NAME = "D1";
    public static final String BRI_NAME = "D2";
    public static final String BLI_NAME = "D3";
    public static final String FRS_NAME = "D2";
    public static final String FLS_NAME = "D0";
    public static final String BRS_NAME = "D3";
    public static final String BLS_NAME = "D2";
    public static final String I_NAME = "I0";
    public static final String F_NAME = "F1";
    public static final String BS_NAME = "BS5";
    public static final String FS_NAME = "FS0";
    public static final String PS_NAME = "PS1";
    public static final String POS_NAME = "POS";
}
