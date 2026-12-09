package org.firstinspires.ftc.teamcode.systems.achived;

import android.provider.Settings;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;

@Configurable
public class LimelightTracking {
    public Limelight3A limelight;

    public static int POLLEN_PIPELINE = 0;
    public static int BLUE_APRIL_TAG_PIPELINE = 1;
    public static int RED_APRIL_TAG_PIPELINE = 2;

    public LimelightTracking(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
    }

    public boolean checkApriltags(){
        LLResult result = limelight.getLatestResult();
        return (result != null && result.isValid() && !result.getFiducialResults().isEmpty());
    }
}
