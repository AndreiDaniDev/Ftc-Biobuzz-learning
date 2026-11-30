package org.firstinspires.ftc.teamcode.systems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.systems.helpers.GoalManager;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;
import org.firstinspires.ftc.teamcode.systems.helpers.MathTricks;
import org.firstinspires.ftc.teamcode.systems.helpers.Point2D;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

/// make a settings inside class ///
public class Shooter {
    private final CachingServo servoGate, servoHood;
    private final AnalogInput servoGateAnalog;

    public static class Settings{
        public String servo_gate_name;
        public String servo_hood_name;
        public String servo_gate_analog_name;

        /// servo positions ///
        public double min_hood_angle = 0.8f;
        public double max_hood_angle = 0.8f;

        public double gate_open_angle = 0.8f;
        public double gate_closed_angle = 0.54f;

        public double dist_from_center = -1.811f;

        /// ---> separate flywheel class <--- ///
        public int max_cycle_time_ms = 800;

        public double tuning_hood_angle = 0.8f;
        public double tuning_flywheel_velocity = 0f;

        /// ---> variables for checking <--- ///
        public double voltage_gate_closed = 0f;
        public double voltage_gate_opened = 0f;
        public double max_delta_voltage = 0f;

        public FlywheelMotor.Settings flywheel_settings = new FlywheelMotor.Settings();
    }

    /// shooter states and timer ///
    public enum ShooterState{ RUNNING, SHOOTING, STOPPED };
    public ShooterState shooterState, previousState;

    private ElapsedTime shootTimer;
    private double last_timestamp = 0;

    private Settings settings;
    public FlywheelMotor flywheel;

    /// ---> class constructor <--- ///
    public Shooter(HardwareMap hardwareMap, Settings settings){
        this.settings = settings;

        /// ---> init motors & sensors & subclasses <--- ///
        flywheel = new FlywheelMotor(hardwareMap, this.settings.flywheel_settings);
        servoGate = new CachingServo(hardwareMap.get(Servo.class, this.settings.servo_gate_name));
        servoHood = new CachingServo(hardwareMap.get(Servo.class, this.settings.servo_hood_name));
        servoGateAnalog = hardwareMap.get(AnalogInput.class, this.settings.servo_gate_analog_name);

        /// ---> init simpler variables <--- ///
        shootTimer = new ElapsedTime();
        shooterState = ShooterState.STOPPED;
        previousState = ShooterState.STOPPED;
    }

    /// ---> shooting methods :D ///
    public void setGateOpened(){ servoGate.setPosition(this.settings.gate_open_angle); }
    public void setGateClosed(){ servoGate.setPosition(this.settings.gate_closed_angle); }

    /// ---> update states <--- ///
    public double getServoAnalog(){ return servoGateAnalog.getVoltage(); }

    /// ---> is gate closed <--- ///
    public boolean isGateClosed(){
        return Math.abs(getServoAnalog() - this.settings.voltage_gate_closed) <= this.settings.max_delta_voltage;
    };

    public boolean isGateOpened(){
        return Math.abs(getServoAnalog() - this.settings.voltage_gate_opened) <= this.settings.max_delta_voltage;
    };

    public boolean isShootingFinished(){
        return (shootTimer.milliseconds() - last_timestamp > this.settings.max_cycle_time_ms);
    }

    /// ---> update shooter subsystems <--- ///
    public void update_shooter(Pose follower_pose, Point2D goal, boolean is_turret_ready){
        double x = follower_pose.x(), y = follower_pose.y(), heading = follower_pose.heading();
        double hive_offset = GoalManager.getHiveOffsetX(x, y, goal);

        double distance_to_hive = Math.hypot(
            x - goal.x + hive_offset, y - goal.y
        ) + this.settings.dist_from_center;

        /// do this :) ///
        double flywheel_target_speed, hood_target_angle;

        if(GlobalStates.runningState != GlobalStates.RunningState.TUNING){
            flywheel_target_speed = compute_flywheel_velocity(distance_to_hive);
            hood_target_angle = compute_hood_angle(distance_to_hive);
        }else{ /// we are in tuning mode ///
            flywheel_target_speed = this.settings.tuning_flywheel_velocity;
            hood_target_angle = this.settings.tuning_hood_angle;
        }

        /// ---> clamp to not force the servo <--- ///
        hood_target_angle = MathTricks.clamp(
            hood_target_angle,
            this.settings.min_hood_angle,
            this.settings.max_hood_angle
        );

        switch(shooterState){
            case RUNNING:
                setGateClosed();
                flywheel.setPower(flywheel_target_speed);
                servoHood.setPosition(hood_target_angle);

                break;
            case SHOOTING:
                flywheel.setPower(flywheel_target_speed);
                servoHood.setPosition(hood_target_angle);

                if(!(flywheel.isReady() && is_turret_ready)) {
                    shooterState = ShooterState.RUNNING; break;
                }

                /// take a time stamp ///
                if(previousState != ShooterState.SHOOTING){
                    last_timestamp = shootTimer.milliseconds();
                }

                setGateOpened(); /// open gate and shoot ///
                if(isShootingFinished()){
                    shooterState = ShooterState.RUNNING;
                }

                break;
            case STOPPED:
                setGateClosed();
                flywheel.stop();
                break;
        }

        previousState = shooterState;
    }

    public double compute_flywheel_velocity(double dist){
        return 0; /// need to put
    }

    public double compute_hood_angle(double dist){
        return 0.8f;
        // return MathTricks.clamp(0.8f, this.settings.min_hood_angle, this.settings.max_hood_angle); /// need to put
    }
}
