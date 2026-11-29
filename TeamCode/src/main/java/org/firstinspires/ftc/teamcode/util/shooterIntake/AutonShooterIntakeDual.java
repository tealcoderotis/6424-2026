package org.firstinspires.ftc.teamcode.util.shooterIntake;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.BlockedBehavior;
import com.pedropathing.ivy.behaviors.ConflictBehavior;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.pedropathing.ivy.groups.Groups;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

@Deprecated(forRemoval=true)
public class AutonShooterIntakeDual {
    private final String INTAKE_HARDWARE_MAP = "intake";
    private final String SHOOTER_HARDWARE_MAP = "shooter";
    private final String SHOOTER_SECONDAR_HARDWARE_MAP = "";
    private final String GATE_HARDWARE_MAP = "gate";
    //private final String ROLLER_LEFT_HARDWARE_MAP = "leftIntake";
    //private final String ROLLER_RIGHT_HARDWARE_MAP = "rightIntake";
    private final double SHOOTER_SHOOT_VELOCITY = 2800;
    private final double INDEXER_SHOOT_POWER = 1;
    private final double INDEXER_INTAKE_POWER = 1;
    //private final double ROLLER_LEFT_POWER = 1;
    //private final double ROLLER_RIGHT_POWER = 1;
    private final double VELOCITY_TOLERANCE = 250;
    private final double GATE_CLOSED_POSITION = 0;
    private final double GATE_OPEN_POSITION = 1;
    private final long PREPARE_TIME = 3000;
    private boolean isPrepared = false;
    private DcMotor intakeMotor;
    private DcMotorEx shooterMotor;
    private DcMotorEx shooterMotorSecondary;
    private Servo gate;
    //private CRServo leftRoller;
    //private CRServo rightRoller;
    private int shootingTime = 0;
    private long startShootingTime;
    private long startPrepTime;

    public AutonShooterIntakeDual(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotor.class, INTAKE_HARDWARE_MAP);
        shooterMotor = hardwareMap.get(DcMotorEx.class, SHOOTER_HARDWARE_MAP);
        shooterMotorSecondary = hardwareMap.get(DcMotorEx.class, SHOOTER_SECONDAR_HARDWARE_MAP);
        gate = hardwareMap.get(Servo.class, GATE_HARDWARE_MAP);
        /*leftRoller = hardwareMap.get(CRServo.class, ROLLER_LEFT_HARDWARE_MAP);
        rightRoller = hardwareMap.get(CRServo.class, ROLLER_RIGHT_HARDWARE_MAP);*/

        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        gate.setPosition(GATE_CLOSED_POSITION);

        /*leftRoller.setPower(0);
        rightRoller.setPower(0);
        leftRoller.setDirection(DcMotorSimple.Direction.REVERSE);*/
    }

    public Command prepareShooting() {
        Command command = Command.build()
                .setStart(new PrepareShooting())
                .setExecute(() -> {})
                .setDone(new DonePrepareShooting())
                .setEnd(new StopPrepareShooting())
                .requiring(this)
                .setInterruptedBehavior(InterruptedBehavior.END)
                .setBlockedBehavior(BlockedBehavior.QUEUE)
                .setConflictBehavior(ConflictBehavior.QUEUE)
                .setPriority(0);
        return command;
    }

    private class PrepareShooting implements Runnable {
        public void run() {
            shooterMotor.setVelocity(SHOOTER_SHOOT_VELOCITY);
            shooterMotorSecondary.setVelocity(SHOOTER_SHOOT_VELOCITY);
            startPrepTime = System.currentTimeMillis();
        }
    }

    private class DonePrepareShooting implements BooleanSupplier {
        public boolean getAsBoolean() {
            return System.currentTimeMillis() >= startPrepTime + PREPARE_TIME;
        }
    }

    private class StopPrepareShooting implements Consumer<EndCondition> {
        public void accept(EndCondition endCondition) {
            if (endCondition == EndCondition.INTERRUPTED) {
                shooterMotor.setVelocity(0);
                shooterMotorSecondary.setVelocity(0);
            }
            else if (endCondition == EndCondition.NATURALLY) {
                isPrepared = true;
            }
        }
    }

    public Command shoot(int time) {
        Command command = Command.build()
                .setStart(new BeginShooting(time))
                .setExecute(() -> {})
                .setDone(new DoneShooting())
                .setEnd(new StopShooting())
                .requiring(this)
                .setInterruptedBehavior(InterruptedBehavior.END)
                .setBlockedBehavior(BlockedBehavior.QUEUE)
                .setConflictBehavior(ConflictBehavior.QUEUE)
                .setPriority(0);
        if (!isPrepared) {
            return Groups.sequential(prepareShooting(), command);
        }
        else {
            return command;
        }
    }

    private class BeginShooting implements Runnable {
        int tempShootingTime;
        public BeginShooting(int time) {
            tempShootingTime = time;
        }

        public void run() {
            shootingTime = tempShootingTime;
            startShootingTime = System.currentTimeMillis();
            intakeMotor.setPower(INDEXER_SHOOT_POWER);
            gate.setPosition(GATE_OPEN_POSITION);
        }
    }

    private class DoneShooting implements BooleanSupplier {
        public boolean getAsBoolean() {
            return System.currentTimeMillis() >= startShootingTime + shootingTime;
        }
    }

    private class StopShooting implements Consumer<EndCondition> {
        public void accept(EndCondition endCondition) {
            isPrepared = false;
            shooterMotor.setVelocity(0);
            shooterMotorSecondary.setVelocity(0);
            intakeMotor.setPower(0);
            gate.setPosition(GATE_CLOSED_POSITION);
        }
    }

    public Command intake() {
        Command command = Command.build()
                .setStart(new BeginIntaking())
                .setExecute(() -> {})
                .setDone(() -> false)
                .setEnd(new StopIntaking())
                .requiring(this)
                .setInterruptedBehavior(InterruptedBehavior.END)
                .setBlockedBehavior(BlockedBehavior.QUEUE)
                .setConflictBehavior(ConflictBehavior.QUEUE)
                .setPriority(0);
        return command;
    }

    private class BeginIntaking implements Runnable {
        public void run() {
            intakeMotor.setPower(INDEXER_INTAKE_POWER);
            /*leftRoller.setPower(ROLLER_LEFT_POWER);
            rightRoller.setPower(ROLLER_RIGHT_POWER);*/
        }
    }

    private class StopIntaking implements Consumer<EndCondition> {
        public void accept(EndCondition endCondition) {
            intakeMotor.setPower(0);
            /*leftRoller.setPower(0);
            rightRoller.setPower(0);*/
        }
    }
}
