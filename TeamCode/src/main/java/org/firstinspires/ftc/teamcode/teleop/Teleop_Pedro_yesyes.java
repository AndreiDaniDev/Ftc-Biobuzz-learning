package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;
import org.firstinspires.ftc.teamcode.systems.DriveTrainPedro;
import org.firstinspires.ftc.teamcode.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.systems.Shooter;
import org.firstinspires.ftc.teamcode.systems.Turret;

import java.util.List;

@TeleOp(name = "TeleOP - Pedro - Field Centric", group = "Linear OpMode")
public class Teleop_Pedro_yesyes extends LinearOpMode {

    private LittleDash lilDash;

    /// starting pose for red alliance ///
    private Pose starting_pose = new Pose(9, 9, Math.toRadians(90));
    private Gamepad gamepad_now, gamepad_old;

    public List <LynxModule> lynxModules;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry.addData("status : ", "initialized :)");
        telemetry.update(); /// status update to driver hub ///

        GlobalStates.runningState = GlobalStates.RunningState.TELEOP;

        /// ---> init classes <--- ///
        lilDash = new LittleDash(hardwareMap);
        lynxModules = hardwareMap.getAll(LynxModule.class);

        for(LynxModule hub : lynxModules){
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        waitForStart();

        if(isStopRequested()){ return; }

        gamepad_old = new Gamepad();

        for(; opModeIsActive(); ) {
            for(LynxModule hub : lynxModules){
                hub.clearBulkCache();
            }

            /// ---> update classes <--- ///
            gamepad_now = gamepad1;

            lilDash.handleControls(gamepad_now, gamepad_old);
            lilDash.updateStates();
            lilDash.updateFieldCentric(gamepad_now);

            /// copy gamepad and update telemetry ///
            gamepad_old = gamepad_now;
            lilDash.updateTelemetry(telemetry);
        }

        return; /// i like it with this :)
    }
}
