package org.firstinspires.ftc.teamcode.systems.achived;

import android.provider.Settings;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Configurable
public class LimelightTracking {
    public Limelight3A limelight;

    public static int POLLEN_PIPELINE = 0;
    public static int BLUE_APRIL_TAG_PIPELINE = 1;
    public static int RED_APRIL_TAG_PIPELINE = 2;

    public static double lens_x_dist_center = 0;
    public static double lens_y_dist_center = 0;

    public static double alpha_pitch_angle = 0;
    public static double height_from_ground = 0;

    public LimelightTracking(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(75); /// 75 Hz - don't need much more than this
    }

    public boolean checkApriltags(){
        LLResult result = limelight.getLatestResult();
        return (result != null && result.isValid() && !result.getFiducialResults().isEmpty());
    }

    /// ---> pollen and ball detection and tracking <--- ///
    public double getDistanceTarget(double ty){
        double ang = ty + alpha_pitch_angle;
        double height = -height_from_ground; ///
        return height / Math.tan(Math.toRadians(ang));
    }

    public Pose trackPollen(Telemetry telemetry){
        LLResult result = limelight.getLatestResult();

        telemetry.addLine("------> limelight status <------");
        telemetry.addData("result : ", (result != null && result.isValid()));

        if(result != null && result.isValid()){
            double dist = getDistanceTarget(-result.getTy());

            // double px = +Math.toRadians(result.h ());
            // double py = -Math.toRadians(result.getTyNC());
            //
            // double tanx = Math.tan(px), tany = Math.tan(py);
            //
            // double norm = Math.sqrt(1 + tanx * tanx + tany * tany);

            telemetry.addData("area : ", result.getTa());
            telemetry.addData("tx : ", result.getTx());
            telemetry.addData("ty : ", result.getTy());

            telemetry.addData("dist to ball : ", dist);
        }

        return null;
    }
}
