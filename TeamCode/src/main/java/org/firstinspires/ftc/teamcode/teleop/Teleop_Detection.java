package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.systems.limelight_systems.LimelightDetection;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;

@TeleOp(name = "TeleOP - Detection", group = "Linear OpMode")
public class Teleop_Detection extends LinearOpMode {

    private LittleDash lilDash;
    private LimelightDetection detection;

    /// starting pose for red alliance ///
    private Pose starting_pose = new Pose(9, 9, Math.toRadians(90));

    private Gamepad gamepad1_now = new Gamepad(), gamepad1_old = new Gamepad();
    private Gamepad gamepad2_now = new Gamepad(), gamepad2_old = new Gamepad();

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry.addData("status : ", "initialized :)");
        telemetry.update(); /// status update to driver hub ///

        GlobalStates.runningState = GlobalStates.RunningState.TELEOP;
        GlobalStates.alliance = GlobalStates.Alliances.RED;

        /// ---> init classes <--- ///
        lilDash = new LittleDash(hardwareMap);

        detection = new LimelightDetection(hardwareMap);
        detection.limelight.start();

        waitForStart();

        if(isStopRequested()){ return; }

        for(; opModeIsActive(); ) {
            /// ---> copy controllers (no change during this loop time) <--- ///
            gamepad1_old.copy(gamepad1_now); gamepad2_old.copy(gamepad2_now);
            gamepad1_now.copy(gamepad1); gamepad2_now.copy(gamepad2);

            /// ---> update classes & telemetry <--- ///
            lilDash.handleControls(gamepad1_now, gamepad1_old);
            lilDash.updateStates();
            lilDash.updateFieldCentric(gamepad1_now);

            if(lilDash.sys_states == LittleDash.SystemStates.INTAKE){
                gamepad1.rumble(100); /// 100 ms
            }

            LLResultTypes.DetectorResult target = detection.getResult(lilDash.driveTrain.follower.pose());

            telemetry.addData("exists in neural network : ", (target != null));

            if(target != null){
                telemetry.addLine("------> Limelight data <------");

                Pose ballProjection = detection.ball_project(
                    target.getTargetXDegrees(), target.getTargetYDegrees(), lilDash.driveTrain.follower.pose()
                );

                telemetry.addData("ball name & id : ", "%s %d", target.getClassName(), target.getClassId());
                telemetry.addData("target x : ", ballProjection.x());
                telemetry.addData("target y : ", ballProjection.y());
            }

            lilDash.updateTelemetry(telemetry);
        }

        return; /// i like it with this :)
    }
}
