package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.systems.DriveTrainPedro;
import org.firstinspires.ftc.teamcode.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.systems.Shooter;
import org.firstinspires.ftc.teamcode.systems.Turret;
import org.firstinspires.ftc.teamcode.systems.limelight_systems.LimelightTracking;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;
import org.firstinspires.ftc.teamcode.systems.helpers.GoalManager;
import org.firstinspires.ftc.teamcode.systems.motor_controllers.BatteryVoltageClass;

import java.util.List;

@Configurable
public class TopDash {
    public DriveTrainPedro driveTrain;
    public IntakeTransfer intakeTransfer;
    // public LimelightTracking vision;

    public static class ShootingPair{
        public Shooter shooter;
        public Turret turret;

        public Turret.Settings turret_settings = new Turret.Settings();
        public Shooter.Settings shooter_settings = new Shooter.Settings();
    };

    public static ShootingPair pollen = new ShootingPair();
    public static ShootingPair nectar = new ShootingPair();

    BatteryVoltageClass batteryVoltageDS;

    public List<LynxModule> lynxModules;

    /// ---> telemetry for panels & graphs <--- ///
    private final TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

    /// ---> little states and starting pose <--- ///
    public enum SystemStates {
        INTAKE, REVERSE_INTAKE, SHOOTING, SUDDEN_STOP_SHOOTING, DEFAULT
    };

    public SystemStates sys_states;

    public static Pose starting_pose = new Pose(41, 64, Math.toRadians(180));

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    static { /// init names for turret ///
        pollen.turret_settings.servo_leftt_name = "Turela_left_pollen";
        pollen.turret_settings.servo_rightt_name = "Turela_right_pollen";
        pollen.turret_settings.servo_analog_name = "Servo_turela_analog_pollen";

        nectar.turret_settings.servo_leftt_name = "Turela_left_nectar";
        nectar.turret_settings.servo_rightt_name = "Turela_right_nectar";
        nectar.turret_settings.servo_analog_name = "Servo_turela_analog_nectar";

        // turret_settings.min_turret_angle = -180;
        // turret_settings.max_turret_angle = +180;
        // turret_settings.over_limit_angle = 0;
        //
        // turret_settings.min_servo_pos = 0.045f;
        // turret_settings.max_servo_pos = 0.960f;
        //
        // turret_settings.voltage_at_min = 0.318f;
        // turret_settings.voltage_at_max = 2.952f;
        // turret_settings.max_delta_voltage = 0.3f;
        //
        // turret_settings.dist_from_center = -1.811;
        // turret_settings.turret_angle_offset = -90f;
        //
        // turret_settings.tuning_turret_angle = 0.5025;
    };

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    static{ /// init names for shooter ///
        pollen.shooter_settings.servo_gate_name = "Gate_pollen";
        pollen.shooter_settings.servo_hood_name = "Reglaj_pollen";
        pollen.shooter_settings.servo_gate_analog_name = "Servo_gate_analog_pollen";
        pollen.shooter_settings.flywheel_settings.motor_name = "MSHT_pollen";

        nectar.shooter_settings.servo_gate_name = "Gate_nectar";
        nectar.shooter_settings.servo_hood_name = "Reglaj_nectar";
        nectar.shooter_settings.servo_gate_analog_name = "Servo_gate_analog_nectar";
        nectar.shooter_settings.flywheel_settings.motor_name = "MSHT_nectar";
    }

    static { /// init parameters for shooter ///
        pollen.shooter_settings.gate_open_angle = 0.8;
        pollen.shooter_settings.gate_closed_angle = 0.54;
        pollen.shooter_settings.max_cycle_time_ms = 800;

        pollen.shooter_settings.min_hood_angle = 0.8f;
        pollen.shooter_settings.max_hood_angle = 0.8f;

        pollen.shooter_settings.voltage_gate_opened = 2.015f;
        pollen.shooter_settings.voltage_gate_closed = 1.610f;
        pollen.shooter_settings.max_delta_voltage = 0.3f;

        pollen.shooter_settings.dist_from_center = -1.811;

        pollen.shooter_settings.tuning_hood_angle = 0.8f;
        pollen.shooter_settings.tuning_flywheel_velocity = 1420f;

        nectar.shooter_settings.gate_open_angle = 0.8;
        nectar.shooter_settings.gate_closed_angle = 0.54;
        nectar.shooter_settings.max_cycle_time_ms = 800;

        nectar.shooter_settings.min_hood_angle = 0.8f;
        nectar.shooter_settings.max_hood_angle = 0.8f;

        nectar.shooter_settings.voltage_gate_opened = 2.015f;
        nectar.shooter_settings.voltage_gate_closed = 1.610f;
        nectar.shooter_settings.max_delta_voltage = 0.3f;

        nectar.shooter_settings.dist_from_center = -1.811;

        nectar.shooter_settings.tuning_hood_angle = 0.8f;
        nectar.shooter_settings.tuning_flywheel_velocity = 1420f;
    };

    static { /// init flywheel settings ///
        pollen.shooter_settings.flywheel_settings.kP = 0f;
        pollen.shooter_settings.flywheel_settings.kV = 0f;
        pollen.shooter_settings.flywheel_settings.kS = 0f;
        pollen.shooter_settings.flywheel_settings.min_shooter_rpm = 0;
        pollen.shooter_settings.flywheel_settings.max_shooter_rpm = 4000;
        pollen.shooter_settings.flywheel_settings.max_delta_speed = 100; /// ticks / s
        pollen.shooter_settings.flywheel_settings.nominalVoltage = 12.0f; /// target

        nectar.shooter_settings.flywheel_settings.kP = 0f;
        nectar.shooter_settings.flywheel_settings.kV = 0f;
        nectar.shooter_settings.flywheel_settings.kS = 0f;
        nectar.shooter_settings.flywheel_settings.min_shooter_rpm = 0;
        nectar.shooter_settings.flywheel_settings.max_shooter_rpm = 4000;
        nectar.shooter_settings.flywheel_settings.max_delta_speed = 100; /// ticks / s
        nectar.shooter_settings.flywheel_settings.nominalVoltage = 12.0f; /// target
    }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public TopDash(HardwareMap hardwareMap){
        driveTrain = new DriveTrainPedro(hardwareMap);
        intakeTransfer = new IntakeTransfer(hardwareMap);

        pollen.turret = new Turret(hardwareMap, pollen.turret_settings);
        pollen.shooter = new Shooter(hardwareMap, pollen.shooter_settings);

        nectar.turret = new Turret(hardwareMap, nectar.turret_settings);
        nectar.shooter = new Shooter(hardwareMap, nectar.shooter_settings);

        // vision = new LimelightTracking(hardwareMap);
        batteryVoltageDS = new BatteryVoltageClass(hardwareMap);

        /// ---> caching motors <--- ///
        lynxModules = hardwareMap.getAll(LynxModule.class);
        for(LynxModule hub : lynxModules){
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        sys_states = SystemStates.DEFAULT;

        intakeTransfer.setRampUp();
        this.update();
    }

    public static double trigger_threshold = 0.5f;
    public boolean toggleTrigger(double now, double old){
        return now >= trigger_threshold && old < trigger_threshold;
    }

    public void handleControls(Gamepad gamepad, Gamepad prev_gamepad){
        // if(gamepad.triangle && !prev_gamepad.triangle){ intakeTransfer.toggleFlower(); }
        if(gamepad.dpad_down){ driveTrain.follower.setPose(starting_pose); }
        if(gamepad.circle){ sys_states = SystemStates.DEFAULT; }

        if(gamepad.touchpad && !prev_gamepad.touchpad){
            GlobalStates.runningState = ((GlobalStates.runningState != GlobalStates.RunningState.TUNING)
                ? GlobalStates.RunningState.TUNING : GlobalStates.RunningState.TELEOP
            );
        }

        // if(gamepad.square){ sys_states = SystemStates.SHOOTING; }

        if(toggleTrigger(gamepad.left_trigger, prev_gamepad.left_trigger) ||
            (gamepad.right_stick_button && !prev_gamepad.right_stick_button)
        ){
            intakeTransfer.toggleFlower();
        }

        // if(toggleTrigger(gamepad.right_trigger, prev_gamepad.right_trigger) && shooter.shooterState != Shooter.ShooterState.SHOOTING){
        //     // sys_states = SystemStates.SHOOTING;
        //     // shooter.shooterState = Shooter.ShooterState.SHOOTING;
        //     // shooter.resetTimestamp();
        // }

        /// ---> update if collect xor reverse (if both no) <--- ///
        boolean during_shooting = (
            sys_states == SystemStates.SHOOTING ||
                sys_states == SystemStates.SUDDEN_STOP_SHOOTING
        );

        if((gamepad.left_bumper || gamepad.right_bumper) && !during_shooting){
            if(gamepad.left_bumper && !prev_gamepad.left_bumper){
                sys_states = (sys_states == SystemStates.REVERSE_INTAKE
                    ? SystemStates.DEFAULT : SystemStates.REVERSE_INTAKE
                );
            }else if(gamepad.right_bumper && !prev_gamepad.right_bumper){
                sys_states = (sys_states == SystemStates.INTAKE
                    ? SystemStates.DEFAULT : SystemStates.INTAKE
                );
            }
        }
    }

    public void updateStates(){
        // if(sys_states == SystemStates.SHOOTING && !turret.isReady()){
        //     sys_states = SystemStates.SUDDEN_STOP_SHOOTING; /// this became bad ///
        // }

        if(sys_states == SystemStates.DEFAULT){ /// default state ///
            intakeTransfer.feedOff(); /// intake & transfer off ///
            // shooter.shooterState = Shooter.ShooterState.RUNNING;
        }else if(sys_states == SystemStates.INTAKE){ /// intake ///
            intakeTransfer.feedCollect();
            // shooter.shooterState = Shooter.ShooterState.RUNNING;
        }else if(sys_states == SystemStates.REVERSE_INTAKE){ /// reverse ///
            intakeTransfer.feedReverse();
            // shooter.shooterState = Shooter.ShooterState.RUNNING;
        }else if(sys_states == SystemStates.SHOOTING){ /// cycle ///
            // shooter.setGateOpened();
            //
            // if(shooter.isGateOpened()){ intakeTransfer.feedShoot(); }else{ intakeTransfer.feedOff(); }
            // shooter.shooterState = Shooter.ShooterState.SHOOTING;
            //
            // if(shooter.isShootingFinished()){
            //     sys_states = SystemStates.INTAKE;
            // }
        }else if(sys_states == SystemStates.SUDDEN_STOP_SHOOTING){ /// turret is rotating ///
            intakeTransfer.setPowers(0, -1); // shooter.setGateClosed();
            // shooter.shooterState = Shooter.ShooterState.RUNNING;

            /// ---> needs to be implemented <--- ///
            // if(turret.isReady() && shooter.isGateClosed()){
            //     sys_states = SystemStates.SHOOTING;
            // }
        }
    }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public void update(){
        for(LynxModule hub : lynxModules){
            hub.clearBulkCache();
        }

        /// ---> needs to be implemented <--- ///
        Pose pose = driveTrain.follower.pose();
        Pose goal = GoalManager.getGoalPose(pose.x(), pose.y());

        // turret.update_turret(pose, goal);
        // shooter.update_shooter(pose, goal, batteryVoltageDS.getVoltage(), turret.isReady());

        pollen.shooter.flywheel.setPower(batteryVoltageDS.getVoltage(), 1500);
        nectar.shooter.flywheel.setPower(batteryVoltageDS.getVoltage(), 1500);

        driveTrain.follower.update();
    }

    public void updateRobotCentric(Gamepad gamepad){
        driveTrain.updateRobotCentric(gamepad);
        this.update(); /// update ///
    }

    public void updateFieldCentric(Gamepad gamepad){
        driveTrain.updateFieldCentric(gamepad);
        this.update(); /// update ///
    }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public void updateTelemetry(Telemetry telemetry){
        telemetry.addLine("------> odometry values <------");
        telemetry.addData("x : ", driveTrain.follower.pose().x());
        telemetry.addData("y : ", driveTrain.follower.pose().y());
        telemetry.addData("heading : ", Math.toDegrees(driveTrain.follower.pose().heading()));
        // telemetry.addData("dist to hive : ", shooter.distance_to_hive);

        panels.addData("graph.battery : ", batteryVoltageDS.getVoltage());

        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///

        telemetry.addLine("\n------> servo analogs <------");
        // telemetry.addData("servo gate voltage : ", shooter.getServoAnalog());
        // telemetry.addData("servo turret voltage : ", turret.getServoAnalog());

        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///

        telemetry.addLine("\n------> shooter & flywheel <------");
        // telemetry.addData("shooter flywheel velocity : ", shooter.flywheel.getVelocity());
        // telemetry.addData("shooter flywheel target vel : ", shooter.flywheel.target_velocity);

        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///

        telemetry.addLine("------> is ready for each system <------");
        // telemetry.addData("turret - isReady -> ", turret.isReady());
        // telemetry.addData("flywheel - isReady", shooter.flywheel.isReady());

        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///

        telemetry.addLine("------> robot states <------");
        telemetry.addData("robot state : ", sys_states);
        // telemetry.addData("shooter state : ", shooter.shooterState);

        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///
        /// ---------------------------------------------------------------------------------- ///

        // telemetry.addLine("------> limelight data <------");
        // telemetry.addData("limelight check april tags : ", vision.checkApriltags());

        telemetry.update();
    }
}
