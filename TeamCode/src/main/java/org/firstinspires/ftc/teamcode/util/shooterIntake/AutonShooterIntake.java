package org.firstinspires.ftc.teamcode.util.shooterIntake;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.BlockedBehavior;
import com.pedropathing.ivy.behaviors.ConflictBehavior;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class AutonShooterIntake {
    private final String INTAKE_HARDWARE_MAP = "intake";
    private final String SHOOTER_HARDWARE_MAP = "shooter";
    private final String GATE_HARDWARE_MAP = "gate";
    //private final String ROLLER_LEFT_HARDWARE_MAP = "leftIntake";
    //private final String ROLLER_RIGHT_HARDWARE_MAP = "rightIntake";
    private final double SHOOTER_SHOOT_VELOCITY = 2800;
    private final double INDEXER_SHOOT_POWER = 0.8;
    private final double INDEXER_INTAKE_POWER = 1;
    //private final double ROLLER_LEFT_POWER = 1;
    //private final double ROLLER_RIGHT_POWER = 1;
    private final double VELOCITY_TOLERANCE = 250;
    private final double GATE_CLOSED_POSITION = 0;
    private final double GATE_OPEN_POSITION = 0.75;
    private final long PREPARE_TIME = 3000;
    private final double RPM_TO_VELOCITY = 28.0/60.0;
    private boolean isPrepared = false;
    private boolean busy = false;
    private boolean startedShooting = false;
    private DcMotor intakeMotor;
    private DcMotorEx shooterMotor;
    private Servo gate;
    //private CRServo leftRoller;
    //private CRServo rightRoller;
    private int shootingTime = 0;
    private Timer shootingTimer;

    public AutonShooterIntake(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotor.class, INTAKE_HARDWARE_MAP);
        shooterMotor = hardwareMap.get(DcMotorEx.class, SHOOTER_HARDWARE_MAP);
        gate = hardwareMap.get(Servo.class, GATE_HARDWARE_MAP);

        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        gate.setPosition(GATE_CLOSED_POSITION);
    }

    public void prepareShooting(double rpm) {
        shooterMotor.setVelocity(rpm * RPM_TO_VELOCITY);
        shootingTimer.resetTimer();
        busy = true;
    }

    public void prepareShooting() {
        prepareShooting(SHOOTER_SHOOT_VELOCITY / RPM_TO_VELOCITY);
    }

    public void beginShooting(int time) {
        shootingTime = time;
    }
    public void stop() {
        intakeMotor.setPower(0);
        shooterMotor.setVelocity(0);
        gate.setPosition(GATE_CLOSED_POSITION);
        shootingTime = 0;
        isPrepared = false;
        startedShooting = false;
        busy = false;
    }

    public void beginIntaking() {
        intakeMotor.setPower(INDEXER_INTAKE_POWER);
        busy = true;
    }

    public boolean isBusy() {
        return busy;
    }

    public void update() {
        if (busy) {
            if (!isPrepared && shootingTimer.getElapsedTime() >= PREPARE_TIME && shootingTime > 0) {
                isPrepared = true;
            }
            else if (shootingTimer.getElapsedTime() >= shootingTime && startedShooting) {
                stop();
            }
            if (isPrepared && !startedShooting) {
                shootingTimer.resetTimer();
                intakeMotor.setPower(INDEXER_SHOOT_POWER);
                gate.setPosition(GATE_OPEN_POSITION);
                startedShooting = true;
            }
        }
    }
}