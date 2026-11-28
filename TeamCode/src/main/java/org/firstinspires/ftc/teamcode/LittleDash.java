package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.systems.DriveTrainPedro;
import org.firstinspires.ftc.teamcode.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.systems.Shooter;
import org.firstinspires.ftc.teamcode.systems.Turret;
import org.firstinspires.ftc.teamcode.systems.helpers.GlobalStates;
import org.firstinspires.ftc.teamcode.systems.helpers.GoalManager;
import org.firstinspires.ftc.teamcode.systems.helpers.Point2D;

@Configurable
public class LittleDash {
    public DriveTrainPedro driveTrain;
    public IntakeTransfer intakeTransfer;
    public Shooter shooter;
    public Turret turret;

    public static Turret.Settings turret_settings = new Turret.Settings();
    public static Shooter.Settings shooter_settings = new Shooter.Settings();

    static { /// init parameters for turret ///
        turret_settings.servo_leftt_name = "Turela_left";
        turret_settings.servo_rightt_name = "Turela_right";
        turret_settings.servo_analog_name = "Servo_turela_analog";
    };

    static { /// init parameters for shooter ///
        shooter_settings.servo_gate_name = "Gate";
        shooter_settings.servo_hood_name = "Reglaj";
        shooter_settings.servo_gate_analog_name = "Servo_gate_analog";
        shooter_settings.flywheel_settings.motor_name = "MSHT";
    };

    private enum SystemStates {
        INTAKE, REVERSE_INTAKE, SHOOTING, SUDDEN_STOP_SHOOTING, NOTHING
    };

    private SystemStates sys_states;

    public static Pose starting_pose = new Pose(9, 9, Math.toRadians(90));

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public LittleDash(HardwareMap hardwareMap){
        driveTrain = new DriveTrainPedro(hardwareMap);
        intakeTransfer = new IntakeTransfer(hardwareMap);
        turret = new Turret(hardwareMap, turret_settings);
        shooter = new Shooter(hardwareMap, shooter_settings);

        sys_states = SystemStates.NOTHING;
    }

    public void handleControls(Gamepad gamepad, Gamepad prev_gamepad){
        if(gamepad.triangle && !prev_gamepad.triangle){
            intakeTransfer.toggleFlower();
        }

        if(gamepad.dpad_down){ /// reset pose ///
            driveTrain.follower.setPose(starting_pose);
        }

        if(gamepad.touchpad && !prev_gamepad.touchpad){
            GlobalStates.runningState = ((GlobalStates.runningState != GlobalStates.RunningState.TUNING)
                ? GlobalStates.RunningState.TUNING : GlobalStates.RunningState.TELEOP
            );
        }

        /// ---> control state manager <--- ///
        if(gamepad.square){ sys_states = SystemStates.SHOOTING; }
    }

    public void updateStates(){
        if(sys_states == SystemStates.INTAKE){
            intakeTransfer.feedCollect();
            shooter.noShoot();
        }else if(sys_states == SystemStates.REVERSE_INTAKE){
            intakeTransfer.feedReverse();
            shooter.noShoot();
        }else if(sys_states == SystemStates.SHOOTING){
            intakeTransfer.feedShoot();
            shooter.tryShoot();
        }else if(sys_states == SystemStates.SUDDEN_STOP_SHOOTING){
            intakeTransfer.setPowers(0, -1);
            shooter.setGateClosed();

            /// ---> needs to be implemented <--- ///
            // if(turret.isReady() && shooter.isGateClosed()){
            //
            // }
        }else if(sys_states == SystemStates.NOTHING){
            intakeTransfer.feedOff();
            shooter.noShoot();
        }
    }

    /// ---> reset pose <--- ///
    public void setPose(Pose pose){ driveTrain.follower.setPose(pose); }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public void updateRobotCentric(Gamepad gamepad){
        /// ---> needs to be implemented <--- ///
    }

    public void updateFieldCentric(Gamepad gamepad){
        /// ---> pose and goal points <--- ///
        Pose pose = driveTrain.follower.pose();
        Point2D goal = GoalManager.getGoalPose(pose.x(), pose.y());

        /// ---> update classes <--- ///
        driveTrain.updateFieldCentric(gamepad);

        turret.update_turret(pose, goal);
        shooter.update_shooter(pose, goal, turret.isReady());
    }

    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///
    /// -------------------------------------------------------------------------------------- ///

    public void updateTelemetry(Telemetry telemetry){
        telemetry.addData("follower x : ", driveTrain.follower.pose().x());
        telemetry.addData("follower y : ", driveTrain.follower.pose().y());
        telemetry.addData("follower heading : ", driveTrain.follower.pose().heading());
        telemetry.addLine();
        telemetry.addData("servo gate voltage : ", shooter.getServoAnalog());
        telemetry.addData("servo turret voltage : ", turret.getServoAnalog());

        telemetry.update();
    }
}
