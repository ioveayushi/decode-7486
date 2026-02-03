package org.firstinspires.ftc.teamcode.roadRunner;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.roadrunner.*;
import com.acmerobotics.roadrunner.ftc.Encoder;
import com.acmerobotics.roadrunner.ftc.FlightRecorder;
import com.acmerobotics.roadrunner.ftc.OverflowEncoder;
import com.acmerobotics.roadrunner.ftc.PositionVelocityPair;
import com.acmerobotics.roadrunner.ftc.RawEncoder;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngularVelocity;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.roadRunner.messages.TwoDeadWheelInputsMessage;

import java.lang.Math;

@Config
public final class TwoDeadWheelLocalizer implements Localizer {

    public static class Params {
        public double parYTicks = -11504;  // parallel wheel offset (ticks)
        public double perpXTicks = -5752;  // perpendicular wheel offset (ticks)
    }

    public static Params PARAMS = new Params();

    public final Encoder par, perp;
    public final IMU imu;

    private int lastParPos, lastPerpPos;
    private Rotation2d lastHeading;
    private boolean initialized = false;

    private final double inPerTick;

    private double lastRawHeadingVel, headingVelOffset;

    private Pose2d pose;

    public TwoDeadWheelLocalizer(HardwareMap hardwareMap, IMU imu, double inPerTick, Pose2d initialPose) {

        // ✔ Using Odometry Computer → each wheel mapped as a MOTOR
        par  = new OverflowEncoder(new RawEncoder(hardwareMap.get(DcMotorEx.class, "par")));
        perp = new OverflowEncoder(new RawEncoder(hardwareMap.get(DcMotorEx.class, "perp")));

        // Reverse if one wheel counts negative when it should be positive
        // par.setDirection(DcMotorSimple.Direction.REVERSE);

        this.imu = imu;
        this.inPerTick = inPerTick;

        FlightRecorder.write("TWO_DEAD_WHEEL_PARAMS", PARAMS);

        pose = initialPose;
    }

    @Override
    public void setPose(Pose2d pose) { this.pose = pose; }

    @Override
    public Pose2d getPose() { return pose; }

    @Override
    public PoseVelocity2d update() {

        PositionVelocityPair parPosVel = par.getPositionAndVelocity();
        PositionVelocityPair perpPosVel = perp.getPositionAndVelocity();

        YawPitchRollAngles angles = imu.getRobotYawPitchRollAngles();

        AngularVelocity angVelDeg = imu.getRobotAngularVelocity(AngleUnit.DEGREES);
        AngularVelocity angVel = new AngularVelocity(
                UnnormalizedAngleUnit.RADIANS,
                (float) Math.toRadians(angVelDeg.xRotationRate),
                (float) Math.toRadians(angVelDeg.yRotationRate),
                (float) Math.toRadians(angVelDeg.zRotationRate),
                angVelDeg.acquisitionTime
        );

        FlightRecorder.write("TWO_DEAD_WHEEL_INPUTS",
                new TwoDeadWheelInputsMessage(parPosVel, perpPosVel, angles, angVel));

        Rotation2d heading = Rotation2d.exp(angles.getYaw(AngleUnit.RADIANS));

        double rawHeadingVel = angVel.zRotationRate;

        // Fix IMU wraparound issue
        if (Math.abs(rawHeadingVel - lastRawHeadingVel) > Math.PI) {
            headingVelOffset -= Math.signum(rawHeadingVel) * 2 * Math.PI;
        }

        lastRawHeadingVel = rawHeadingVel;
        double headingVel = headingVelOffset + rawHeadingVel;

        if (!initialized) {
            initialized = true;

            lastParPos  = parPosVel.position;
            lastPerpPos = perpPosVel.position;
            lastHeading = heading;

            return new PoseVelocity2d(new Vector2d(0, 0), 0);
        }

        int parDelta  = parPosVel.position - lastParPos;
        int perpDelta = perpPosVel.position - lastPerpPos;

        double headingDelta = heading.minus(lastHeading);

        // Core localization math
        Twist2dDual<Time> twist = new Twist2dDual<>(
                new Vector2dDual<>(
                        new DualNum<Time>(new double[] {
                                parDelta - PARAMS.parYTicks * headingDelta,
                                parPosVel.velocity - PARAMS.parYTicks * headingVel
                        }).times(inPerTick),

                        new DualNum<Time>(new double[] {
                                perpDelta - PARAMS.perpXTicks * headingDelta,
                                perpPosVel.velocity - PARAMS.perpXTicks * headingVel
                        }).times(inPerTick)
                ),
                new DualNum<>(new double[] {
                        headingDelta,
                        headingVel
                })
        );

        lastParPos  = parPosVel.position;
        lastPerpPos = perpPosVel.position;
        lastHeading = heading;

        pose = pose.plus(twist.value());

        return twist.velocity().value();
    }
}
