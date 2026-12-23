package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.TopDash;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;

import java.util.List;

@TeleOp(name = "TeleOP - Robot Centric - new robot", group = "Linear OpMode")
public class Teleop_Robot_Centric_TopDash extends LinearOpMode {

    private TopDash bigDash;

    /// starting pose for red alliance ///
    private Pose starting_pose = new Pose(9, 9, Math.toRadians(90));

    private Gamepad gamepad1_now = new Gamepad(), gamepad1_old = new Gamepad();
    private Gamepad gamepad2_now = new Gamepad(), gamepad2_old = new Gamepad();

    public List <LynxModule> lynxModules;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry.addData("status : ", "initialized :)");
        telemetry.update(); /// status update to driver hub ///

        GlobalStates.runningState = GlobalStates.RunningState.TELEOP;
        GlobalStates.alliance = GlobalStates.Alliances.RED;

        /// ---> init classes <--- ///
        bigDash = new TopDash(hardwareMap);

        waitForStart();

        if(isStopRequested()){ return; }

        for(; opModeIsActive(); ) {
            /// ---> copy controllers (no change during this loop time) <--- ///
            gamepad1_old.copy(gamepad1_now); gamepad2_old.copy(gamepad2_now);
            gamepad1_now.copy(gamepad1); gamepad2_now.copy(gamepad2);

            /// ---> update classes & telemetry <--- ///
            bigDash.handleControls(gamepad1_now, gamepad1_old);
            bigDash.updateStates();
            bigDash.updateRobotCentric(gamepad1_now);

            if(bigDash.sys_states == TopDash.SystemStates.INTAKE){
                gamepad1.rumble(100); /// 100 ms
            }

            bigDash.updateTelemetry(telemetry);
        }

        return; /// i like it with this :)
    }
}
