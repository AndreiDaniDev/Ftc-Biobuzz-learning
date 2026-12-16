package org.firstinspires.ftc.teamcode.systems.motor_controllers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Configurable
public class Liniar_Servo{
    public DcMotorEx virtual_encoder;
    public Servo servo;

    public Liniar_Servo(HardwareMap hardwareMap, String servo_name, String servo_encoder){
        virtual_encoder = hardwareMap.get(DcMotorEx.class, servo_encoder);
        servo = hardwareMap.get(Servo.class, servo_name);
    }
}
