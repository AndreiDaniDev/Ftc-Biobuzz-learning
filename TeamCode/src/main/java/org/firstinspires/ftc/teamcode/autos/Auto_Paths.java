package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;
import org.firstinspires.ftc.teamcode.LittleDash;

import javax.sql.CommonDataSource;

import kotlin.sequences.USequencesKt;

public class Auto_Paths{

    /// ---> ivy path builders and commands <--- ///
    private final static PoseFactory poseFactory = PoseFactory.degrees();

    public final static Pose start = poseFactory.of(37.75, 7.75, 90);
    private final static Pose preloadPath = poseFactory.of(7.75, 7.75, 180);
    private final static Pose preloadShoot = poseFactory.of(49.75, 115.75, 32.4712);
    private final static Pose preloadShootControl1 = poseFactory.of(19.75, 28.75, 0);
    private final static Pose preloadShootControl2 = poseFactory.of(16.75, 94.75, 0);
    private final static Pose preloadShootSegment1Start = poseFactory.of(49.75, 115.75, 180);
    private final static Pose preloadShootSegment1End = poseFactory.of(49.75, 115.75, 90);
    private final static Pose shootFlower1 = poseFactory.of(46.75, 133.75, 90);
    private final static Pose goFlower2 = poseFactory.of(25.75, 46.75, 180);
    private final static Pose goFlower2Control1 = poseFactory.of(22.75, 91.75, 0);
    private final static Pose goFlower2Segment1Heading = poseFactory.of(25.75, 46.75, 90);
    private final static Pose goFlower2Segment2Start = poseFactory.of(25.75, 46.75, 90);
    private final static Pose goFlower2Segment2End = poseFactory.of(25.75, 46.75, 180);
    private final static Pose collectFlower2 = poseFactory.of(4.75, 46.75, 180);
    private final static Pose checkHiveLimelightStart = poseFactory.of(4.75, 46.75, 180);
    private final static Pose checkHiveLimelight = poseFactory.of(38, 34, 72);

    public static Path preloadPath() {
        return Paths.line(start, preloadPath).constant(preloadPath);
    }

    public static Path preloadShoot() {
        return Paths.curve(preloadPath, preloadShootControl1, preloadShootControl2, preloadShoot).heading(Interpolator.piecewise().until(0.296, Interpolator.linear(preloadShootSegment1Start, preloadShootSegment1End)).until(1, Interpolator.tangent));
    }

    public static Path shootFlower1() {
        return Paths.line(preloadShoot, shootFlower1).constant(shootFlower1);
    }

    public static Path goFlower2() {
        return Paths.curve(shootFlower1, goFlower2Control1, goFlower2).heading(Interpolator.piecewise().until(0.3676, Interpolator.constant(goFlower2Segment1Heading)).until(1, Interpolator.linear(goFlower2Segment2Start, goFlower2Segment2End)));
    }

    public static Path collectFlower2() {
        return Paths.line(goFlower2, collectFlower2).tangent();
    }

    public static Path checkHiveLimelight() {
        return Paths.line(checkHiveLimelightStart, checkHiveLimelight).linear(checkHiveLimelightStart, checkHiveLimelight);
    }

    public static Command autoRoutine(LittleDash miniDash) {
        return sequential(
            follow(miniDash.driveTrain.follower, preloadPath()),
            follow(miniDash.driveTrain.follower, preloadShoot()),
            follow(miniDash.driveTrain.follower, shootFlower1()),
            follow(miniDash.driveTrain.follower, goFlower2()),
            follow(miniDash.driveTrain.follower, collectFlower2()),
            follow(miniDash.driveTrain.follower, checkHiveLimelight())
        );
    }
}
