package org.firstinspires.ftc.teamcode.autons;

import com.pedropathing.geometry.Pose;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.pedro.PedroCommands;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.globals.Alliance;
import org.firstinspires.ftc.teamcode.util.globals.Globals;

@Autonomous
public class Park extends LinearOpMode {
    private Alliance alliance = Alliance.UNKNOWN;
    private int state = 0;
    @Override
    public void runOpMode() throws InterruptedException {
        Globals.follower = Constants.create(hardwareMap);

        while (opModeInInit()) {
            if (gamepad1.bWasPressed()) {
                alliance = Alliance.RED;
                Globals.follower.setPose(new Pose(60, 7.715, Math.toRadians(90)));
            }
            if (gamepad1.xWasPressed()) {
                alliance = Alliance.BLUE;
                Globals.follower.setPose(new Pose(60, 7.715, Math.toRadians(90)).rotate(Math.toRadians(180), true));
            }
            telemetry.addData("Alliance", alliance.name());
            telemetry.update();
        }
        if (opModeIsActive()) {
            if (alliance != Alliance.UNKNOWN) {
                if (alliance == Alliance.RED) {
                    //Scheduler.schedule(PedroCommands.follow(Globals.follower, ParkPaths.parkRed()));
                }
                else {
                    //Scheduler.schedule(PedroCommands.follow(Globals.follower, ParkPaths.parkBlue()));
                }
                while (opModeIsActive()) {
                    if (alliance == Alliance.RED) {
                        switch (state) {
                            case 0:
                                Globals.follower.followPath(ParkPaths.parkRed());
                                state = 1;
                                break;
                            case 1:
                                if (!Globals.follower.isBusy()) {
                                    state = 2;
                                }
                                break;
                        }
                    }
                    else {
                        switch (state) {
                            case 0:
                                Globals.follower.followPath(ParkPaths.parkBlue());
                                state = 1;
                                break;
                            case 1:
                                if (!Globals.follower.isBusy()) {
                                    state = 2;
                                }
                                break;
                        }
                    }
                    //Scheduler.execute();
                    Globals.writePose(telemetry);
                    telemetry.addData("State", state);
                    Globals.follower.update();
                }
                Globals.alliance = this.alliance;
            }
            else {
                throw new InterruptedException("Please specify an alliance");
            }
        }
    }
}
