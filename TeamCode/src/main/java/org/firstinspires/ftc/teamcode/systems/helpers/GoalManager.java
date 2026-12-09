package org.firstinspires.ftc.teamcode.systems.helpers;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

@Configurable
public class GoalManager {
    public static Pose GOAL_SUP = new Pose(56, 92);
    public static Pose GOAL_INF = new Pose(62, 52);

    public static double midline = 70.7;

    public static Pose getGoalPose(double x, double y){
        return (y <= midline) ? GOAL_INF : GOAL_SUP;
    }

    public static double getHiveOffsetX(double x, double y, Pose goal_pose){
        return 0f; /// nothing implemented for now
    }
}
