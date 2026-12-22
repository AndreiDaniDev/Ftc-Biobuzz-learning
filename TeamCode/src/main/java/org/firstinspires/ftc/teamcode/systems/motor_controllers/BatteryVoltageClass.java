package org.firstinspires.ftc.teamcode.systems.motor_controllers;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

public class BatteryVoltageClass{
    VoltageSensor voltageSensor;
    ElapsedTime timer; double voltage;

    public static int frequency_ms = 200;

    public BatteryVoltageClass(HardwareMap hardwareMap){
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        timer = new ElapsedTime(); timer.startTime();
    }

    public double getVoltage(){
        if(timer.milliseconds() > frequency_ms){
            timer.reset();
            voltage = voltageSensor.getVoltage();
        }
        return voltage;
    }
};
