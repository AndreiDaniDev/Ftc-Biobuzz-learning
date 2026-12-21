package org.firstinspires.ftc.teamcode.systems.achived;

import android.view.animation.DecelerateInterpolator;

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

    public static double CONFIDENCE_THRESHOLD = 0.4;
    /// camera id's ///
    public static final int NEURAL_NETWORK_PIPELINE = 4;
    public static final int YELLOW_CLASS_ID = 0;
    public static final int BLUE_CLASS_ID = 1;
    public static final int RED_CLASS_ID = 2;

    /// constants to get - in INCHES (otherwise pedro will have some cute problems) ///
    public static double CAM_PITCH_DEG = 25.0;   // camera tilt BELOW horizontal
    public static double CAM_H         = 9.2;    // camera lens height above floor, in
    public static double BALL_H        = 3.0;    // ball center height above floor, in
    public static double CAM_X_OFFSET  = 0.0;    // camera FORWARD of robot center, in (mount offset)
    public static double CAM_Y_OFFSET  = 0.0;    // camera LEFT of robot center, in; negative = right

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

    private boolean inview(DetectorResult target, Pose drivetrain_pose){
        return true;
    }

    public DetectorResult getResult(Pose drivetrain_pose){
        LLResult result = limelight.getLatestResult();
        if(result == null || !result.isValid()){ return null; }

        List <DetectorResult> detectedTargets = result.getDetectorResults();
        if(detectedTargets == null || detectedTargets.isEmpty()){ return null; }

        int bestt_idx = -1;
        double max_score = -1e10;

        for(int i = 0; i < detectedTargets.size(); i++){
            DetectorResult target = detectedTargets.get(i);
            double tx = target.getTargetXDegrees();
            double ty = target.getTargetYDegrees();

            double score = getScore(tx, ty);
            if(score > max_score && isGoodColor(target.getClassId())){
                if(target.getConfidence() < CONFIDENCE_THRESHOLD){ continue; }

                if(!inview(target, drivetrain_pose)){ continue; }

                max_score = score; bestt_idx = i;
            }
        }

        return detectedTargets.get(bestt_idx);
    }

    public Pose getBallPose(DetectorResult target){
        if(target == null){ return null; }

        double p = Math.toRadians(CAM_PITCH_DEG);
        double h = CAM_H - BALL_H;

        double tx = Math.toRadians(target.getTargetXDegrees());
        double ty = Math.toRadians(target.getTargetYDegrees());

        double tanTy = Math.tan(ty);

        double denom = Math.sin(p) - tanTy * Math.cos(p);

        if(denom <= 0.02){ return null; }

        double s = h / denom;

        double xr = s * (Math.cos(p) + tanTy * Math.sin(p));
        double yr = -s * Math.tan(tx);

        xr += CAM_X_OFFSET;
        yr += CAM_Y_OFFSET;

        return new Pose(xr, yr);
    }
}
