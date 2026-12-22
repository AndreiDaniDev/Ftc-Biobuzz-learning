package org.firstinspires.ftc.teamcode.systems.limelight_systems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.*;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

@Configurable
public class LimelightDetection {
    public Limelight3A limelight;

    /// camera id's ///
    public static final int NEURAL_NETWORK_PIPELINE = 3;
    public static final int BLUE_CLASS_ID = 0;
    public static final int YELLOW_CLASS_ID = 1;
    public static final int RED_CLASS_ID = 2;

    /// constants to get - in INCHES (otherwise pedro will have some cute problems) ///
    public static double CAM_PITCH_DEG   = 16.0;   // camera tilt BELOW horizontal
    public static double CAM_H           = 7.48;   // camera lens height above floor, in
    public static double BALL_H          = 3.0;    // ball center height above floor, in
    public static double CAM_FWD_OFFSET  = 0.0;    // camera FORWARD of robot center, in (mount offset)
    public static double CAM_LEFT_OFFSET = 0.0;    // camera LEFT of robot center, in; negative = right

    public static double CONFIDENCE_THRESHOLD = 0.4;

    public LimelightDetection(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(50); /// 50 Hz - don't need much more than this

        limelight.pipelineSwitch(NEURAL_NETWORK_PIPELINE);
    }

    /// helper smaller classes ///
    private double getScore(double tx, double ty){
        return -(tx * tx + ty * ty); /// return maybe the best one
    }

    private boolean isGoodColor(int id){
        return (id == YELLOW_CLASS_ID);
    }

    public DetectorResult getResult(Pose drivetrain_pose){
        LLResult result = limelight.getLatestResult();
        if(result == null || !result.isValid()){ return null; }

        List <DetectorResult> detectedTargets = result.getDetectorResults();
        if(detectedTargets == null || detectedTargets.isEmpty()){ return null; }

        int bestt_idx = -1; double max_score = -1e10;

        for(int i = 0; i < detectedTargets.size(); i++){
            DetectorResult target = detectedTargets.get(i);
            double tx = target.getTargetXDegrees();
            double ty = target.getTargetYDegrees();

            double score = getScore(tx, ty);
            if(score > max_score && isGoodColor(target.getClassId())){
                if(target.getConfidence() < CONFIDENCE_THRESHOLD){ continue; }

                Pose ballPose = ball_project(
                    target.getTargetXDegreesNoCrosshair(),
                    target.getTargetYDegreesNoCrosshair(),
                    drivetrain_pose
                ); /// get the ball position ///

                if(ballPose == null || !inView(ballPose)){
                    continue; /// if it isn't in view -> continue
                }

                max_score = score; bestt_idx = i;
            }
        }

        return ((bestt_idx == -1) ? null : detectedTargets.get(bestt_idx));
    }

    /** (tx, ty) in degrees -> field (x, y) of a ball on the floor, or null if above the horizon. */
    public Pose ball_project(double txDeg, double tyDeg, Pose pose) {
        double p = Math.toRadians(this.CAM_PITCH_DEG);
        double h = this.CAM_H - this.BALL_H;
        double tanTx = Math.tan(Math.toRadians(txDeg));
        double tanTy = Math.tan(Math.toRadians(tyDeg));

        double denom = Math.sin(p) - tanTy * Math.cos(p);
        if (denom <= 0.02) return null;
        double s = h / denom;

        double xr = s * (Math.cos(p) + tanTy * Math.sin(p)) + CAM_FWD_OFFSET;   // robot frame, forward
        double yr = -s * tanTx + CAM_LEFT_OFFSET;                                // robot frame, left

        double th = pose.heading();
        double fx = pose.x() + xr * Math.cos(th) - yr * Math.sin(th);
        double fy = pose.y() + xr * Math.sin(th) + yr * Math.cos(th);
        return new Pose(fx, fy);
    }

    /** Is a ball at this field position inside the usable part of the camera image? */
    private boolean inView(Pose ball) {
        return true;

        // double dxw = b.x - pose.x();
        // double dyw = b.y - pose.y();
        // double th = pose.heading();
        // double xr =  dxw * Math.cos(th) + dyw * Math.sin(th);
        // double yr = -dxw * Math.sin(th) + dyw * Math.cos(th);
        //
        // double dx = xr - CAM_FWD_OFFSET;
        // double dy = yr - CAM_LEFT_OFFSET;
        // if (Math.hypot(dx, dy) > MAX_PLAN_RANGE) return false;
        //
        // double p = Math.toRadians(BallTracker.CAM_PITCH_DEG);
        // double h = BallTracker.CAM_H - BallTracker.BALL_H;
        // double zc = dx * Math.cos(p) + h * Math.sin(p);
        // if (zc <= 0) return false;
        // double xc = -dy;
        // double yc = dx * Math.sin(p) - h * Math.cos(p);
        //
        // double txp = Math.toDegrees(Math.atan2(xc, zc));
        // double typ = Math.toDegrees(Math.atan2(yc, zc));
        // return Math.abs(txp) < HFOV_DEG / 2 - FOV_MARGIN_DEG
        //     && Math.abs(typ) < VFOV_DEG / 2 - FOV_MARGIN_DEG;
    }
}
