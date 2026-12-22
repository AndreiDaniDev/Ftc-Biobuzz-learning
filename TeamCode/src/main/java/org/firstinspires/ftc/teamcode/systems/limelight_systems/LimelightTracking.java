package org.firstinspires.ftc.teamcode.systems.limelight_systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Configurable
public class LimelightTracking {
    public Limelight3A limelight;

    public static int BLUE_APRIL_TAG_PIPELINE = 1;
    public static int RED_APRIL_TAG_PIPELINE = 2;

    public LimelightTracking(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(75); /// 75 Hz - don't need much more than this
    }

    public boolean checkApriltags(){
        LLResult result = limelight.getLatestResult();
        return (result != null && result.isValid() && !result.getFiducialResults().isEmpty());
    }
}
