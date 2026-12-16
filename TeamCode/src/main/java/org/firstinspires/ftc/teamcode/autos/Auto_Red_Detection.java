package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.systems.achived.LimelightTracking;

@Autonomous(name = "Auto_Solo", group = "Auto")
public class Auto_Red_Detection extends LinearOpMode {

    private LittleDash miniDash;

    @Override
    public void runOpMode() throws InterruptedException {
        miniDash = new LittleDash(hardwareMap);

        miniDash.limelightTracking.limelight.pipelineSwitch(LimelightTracking.RED_APRIL_TAG_PIPELINE);
        miniDash.limelightTracking.limelight.start();

        Scheduler.reset();

        waitForStart();

        if(isStopRequested()){ return; }

        miniDash.driveTrain.follower.setPose(Auto_Paths.start);
        Scheduler.schedule(Auto_Paths.autoRoutine(miniDash));

        for(; opModeIsActive(); ) {
            Scheduler.execute();
            miniDash.update();
            miniDash.updateStates();
            miniDash.updateTelemetry(telemetry);
        }
    }
}
