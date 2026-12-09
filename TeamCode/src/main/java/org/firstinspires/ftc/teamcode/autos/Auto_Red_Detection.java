package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.LittleDash;
import org.firstinspires.ftc.teamcode.systems.achived.LimelightTracking;

@Autonomous(name = "Auto_Solo", group = "Auto")
public class Auto_Red_Detection extends LinearOpMode {

    /// ---> ivy path builders and commands <--- ///
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(38.75, 8.75, 90);
    private final Pose path1 = poseFactory.of(55.4544, 39.4557, 100);

    public Path path1(){
        return Paths.line(start, path1).linear(start, path1);
    }

    /// Autonomous routine ///
    public Command autoRoutine() {
        return sequential(
            follow(miniDash.driveTrain.follower, path1()),
            Commands.conditional(
                () -> miniDash.limelightTracking.checkApriltags(),
                follow(miniDash.driveTrain.follower, path1()),
                follow(miniDash.driveTrain.follower, path1())
            )
        );
    }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    private LittleDash miniDash;

    @Override
    public void runOpMode() throws InterruptedException {
        miniDash = new LittleDash(hardwareMap);

        miniDash.limelightTracking.limelight.pipelineSwitch(LimelightTracking.RED_APRIL_TAG_PIPELINE);
        miniDash.limelightTracking.limelight.start();

        Scheduler.reset();

        waitForStart();
        if(isStopRequested()){ return; }

        Scheduler.schedule(autoRoutine());

        for(; opModeIsActive(); ) {
            Scheduler.execute();
            miniDash.update();
            miniDash.updateTelemetry(telemetry);
        }

        // Globals.faze = Globals.FAZE.AUTO;
        //
        // MiniDash robot = new MiniDash(hardwareMap);
        // Paths_Auto_Solo.buildPoses();
        // AutoCommands.init(robot);
        // robot.follower.setPose(Paths_Auto_Solo.startPose);
        // robot.initAuto(Paths_Auto_Solo.startPose);
        //
        // Scheduler.reset();
        //
        // waitForStart();
        // if (isStopRequested()) return;
        //
        // Scheduler.schedule(Paths_Auto_Solo.update());
        //
        // while (opModeIsActive()) {
        //     Scheduler.execute();
        //     robot.update();
        //     PoseStorage.lastPose = robot.follower.pose();
        //     robot.updateTelemetry(telemetry);
        // }
    }
}
