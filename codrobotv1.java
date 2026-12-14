package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Config
@TeleOp(name = "Cal Ranit Turbo V12")
public class robotxcodeV1 extends LinearOpMode {

    public static double SHOOTER_VELOCITY = 1200;
    public static boolean USE_ENCODER_VELOCITY = true;
    public static double SHOOTER_RAW_POWER = 0.5;


    private DcMotor frontLeft, frontRight, backLeft, backRight;

    private DcMotor intakeFront;
    private DcMotor intakeMid;
    private DcMotor feeder;
    private DcMotorEx shooter;

    private boolean shooterOn = false;
    private boolean lastXState = false;

    @Override
    public void runOpMode() {

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        frontLeft   = hardwareMap.get(DcMotor.class, "fl");
        frontRight  = hardwareMap.get(DcMotor.class, "fr");
        backLeft    = hardwareMap.get(DcMotor.class, "bl");
        backRight   = hardwareMap.get(DcMotor.class, "br");

        intakeFront = hardwareMap.get(DcMotor.class, "if");
        intakeMid   = hardwareMap.get(DcMotor.class, "im");
        feeder      = hardwareMap.get(DcMotor.class, "fe");
        shooter     = hardwareMap.get(DcMotorEx.class, "sh");


        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        intakeFront.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMid.setDirection(DcMotorSimple.Direction.FORWARD);
        feeder.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);


        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intakeFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMid.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        if (USE_ENCODER_VELOCITY) {
            shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        } else {
            shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        waitForStart();

        while (opModeIsActive()) {
            // --- SASIU MECANUM ---
            double y  = -gamepad1.left_stick_y;
            double x  = gamepad1.left_stick_x * 1.1;
            double rx = gamepad1.right_stick_x;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            frontLeft.setPower((y + x + rx) / denominator);
            backLeft.setPower((y - x + rx) / denominator);
            frontRight.setPower((y - x - rx) / denominator);
            backRight.setPower((y + x - rx) / denominator);

            // --- INTAKE FATA ---
            if (gamepad1.right_trigger > 0.1) {
                intakeFront.setPower(1.0);
            } else if (gamepad1.left_trigger > 0.1) {
                intakeFront.setPower(-0.4);
            } else {
                intakeFront.setPower(0.0);
            }

            // --- INTAKE MID ---
            if (gamepad1.left_bumper) {
                intakeMid.setPower(-0.4);
            } else if (gamepad1.right_bumper) {
                intakeMid.setPower(0.7);
            } else {
                intakeMid.setPower(0.0);
            }

            // --- FEEDER ---
            if (gamepad1.right_bumper) {
                feeder.setPower(1.0);
            } else if (gamepad1.left_trigger > 0.1) {
                feeder.setPower(-0.4);
            } else {
                feeder.setPower(0.0);
            }

            // --- SHOOTER dreptunghi
            boolean currentXState = gamepad1.x;
            if (currentXState && !lastXState) {
                shooterOn = !shooterOn;
            }
            lastXState = currentXState;

            if (shooterOn) {
                if (USE_ENCODER_VELOCITY) {
                    shooter.setVelocity(SHOOTER_VELOCITY);
                } else {
                    shooter.setPower(SHOOTER_RAW_POWER);
                }
            } else {
                if (USE_ENCODER_VELOCITY) {
                    shooter.setVelocity(0);
                } else {
                    shooter.setPower(0.0);
                }
            }

            // Telemetrie
            telemetry.addData("Shooter Status", shooterOn ? "PORNIT" : "OPRIT");
            telemetry.addData("Target Velocity", SHOOTER_VELOCITY);
            telemetry.addData("Actual Velocity (ticks/s)", shooter.getVelocity());
            telemetry.update(); //http://192.168.43.1:8080/dash conectare ftc dashboard
        }
    }
}