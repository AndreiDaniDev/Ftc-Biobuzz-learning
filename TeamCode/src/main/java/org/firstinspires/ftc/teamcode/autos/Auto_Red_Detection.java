package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.systems.limelight_systems.LimelightTracking;

@Autonomous(name = "Auto_Solo", group = "Auto")
public class Auto_Red_Detection extends LinearOpMode {

    private LittleDash miniDash;

    @Override
    public void runOpMode() throws InterruptedException {
        miniDash = new LittleDash(hardwareMap);

        miniDash.vision.limelight.pipelineSwitch(LimelightTracking.RED_APRIL_TAG_PIPELINE);
        miniDash.vision.limelight.start();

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
