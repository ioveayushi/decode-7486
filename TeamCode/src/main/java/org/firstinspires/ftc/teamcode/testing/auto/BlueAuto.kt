package org.firstinspires.ftc.teamcode.testing.auto

import android.graphics.Color
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.ColorSensor
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import com.qualcomm.robotcore.hardware.DistanceSensor
import com.qualcomm.robotcore.hardware.NormalizedColorSensor
import com.qualcomm.robotcore.hardware.PwmControl
import com.qualcomm.robotcore.hardware.ServoImplEx
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit

@Autonomous(name = "BlueAuto")
class BlueAuto : LinearOpMode() {

    private lateinit var flywheelLeft: DcMotorEx
    private lateinit var intake: CRServo
    private lateinit var spdx: CRServo

    private val timer = ElapsedTime()

    private lateinit var frontLeft: DcMotor
    private lateinit var frontRight: DcMotor
    private lateinit var backLeft: DcMotor
    private lateinit var backRight: DcMotor

    private lateinit var prism: ServoImplEx
    private lateinit var spdxColor: ColorSensor
    private lateinit var spdxDist: DistanceSensor
    private lateinit var spdxNorm: NormalizedColorSensor

    private val prismColorsUs = intArrayOf(1050, 1200, 1350, 1500, 1650, 1800, 1940)
    private val prismGreenIndex = 2
    private val prismPurpleIndex = 5
    private val prismRedIndex = 0
    private fun usToPos(us: Int): Double = ((us - 500) / 2000.0).coerceIn(0.0, 1.0)

    private val TICKS_PER_REV = 28.0

    override fun runOpMode() {

        frontLeft = hardwareMap.get(DcMotor::class.java, "lf")
        frontRight = hardwareMap.get(DcMotor::class.java, "rf")
        backLeft = hardwareMap.get(DcMotor::class.java, "lb")
        backRight = hardwareMap.get(DcMotor::class.java, "rb")

        frontLeft.direction = Direction.REVERSE
        backLeft.direction = Direction.REVERSE
        frontRight.direction = Direction.FORWARD
        backRight.direction = Direction.REVERSE

        frontLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        frontRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE

        flywheelLeft = hardwareMap.get(DcMotorEx::class.java, "flywheel")
        flywheelLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        flywheelLeft.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        flywheelLeft.mode = DcMotor.RunMode.RUN_USING_ENCODER

        intake = hardwareMap.get(CRServo::class.java, "intk")
        spdx = hardwareMap.get(CRServo::class.java, "spdx")

        prism = hardwareMap.get(ServoImplEx::class.java, "prism")
        prism.pwmRange = PwmControl.PwmRange(500.0, 2500.0)

        spdxColor = hardwareMap.get(ColorSensor::class.java, "cs")
        spdxDist  = hardwareMap.get(DistanceSensor::class.java, "cs")
        spdxNorm  = hardwareMap.get(NormalizedColorSensor::class.java, "cs")

        prism.position = usToPos(prismColorsUs[prismRedIndex])

        telemetry.addLine("Ready")
        telemetry.update()

        waitForStart()
        if (!opModeIsActive()) return

        updatePrismFromBall()

        driveBackward(.6, 1.1)
        stopDrive()
//
//        flywheelLeft.power = 0.1

        setFlywheelRPM(2900.0)
        intake.power = 0.0

        sleepSafe(3.0)

        spdx.power = -0.18
        sleepSafe(3.0)

        spdx.power = 0.0
        sleepSafe(0.2)

        MoveLeft(.65, 1.0)

        stopFlywheel()
        intake.power = 0.0
        spdx.power = 0.0

        prism.position = usToPos(prismColorsUs[prismRedIndex])

        telemetry.addData("flywheelpower", flywheelLeft.power)
    }

    private fun updatePrismFromBall() {
        val distCm = spdxDist.getDistance(DistanceUnit.CM)
        val distValid = distCm.isFinite() && distCm > 0.0
        val alpha = (spdxNorm.normalizedColors.alpha.coerceIn(0f, 1f) * 255f).toInt()

        val r = spdxColor.red()
        val g = spdxColor.green()
        val b = spdxColor.blue()

        val hsv = FloatArray(3)
        Color.RGBToHSV(r, g, b, hsv)
        val hue = hsv[0]
        val sat = hsv[1]
        val value = hsv[2]

        val inDistCm = 3.4
        val minAlpha = 28

        val ballDetected = distValid && distCm < inDistCm && alpha >= minAlpha

        val prismIdx = if (!ballDetected) {
            prismRedIndex
        } else {
            val colorIsReliable = sat >= 0.12f && value >= 0.12f
            if (colorIsReliable && hue >= 190f) prismPurpleIndex else prismGreenIndex
        }

        prism.position = usToPos(prismColorsUs[prismIdx])

        telemetry.addData("distCm", distCm)
        telemetry.addData("alpha", alpha)
        telemetry.addData("hue", hue)
        telemetry.addData("ballDetected", ballDetected)
        telemetry.update()
    }

    private fun setFlywheelRPM(rpm: Double) {
        val ticksPerSecond = (rpm / 60.0) * TICKS_PER_REV
        flywheelLeft.velocity = ticksPerSecond
    }

    private fun stopFlywheel() {
        flywheelLeft.velocity = 0.0
        flywheelLeft.power = 0.0
    }

    private fun driveBackward(power: Double, seconds: Double) {
        setDrivePower(-power, -power, -power, -power)
        sleepSafe(seconds)
        stopDrive()
    }

    private fun setDrivePower(fl: Double, fr: Double, bl: Double, br: Double) {
        frontLeft.power = fl
        frontRight.power = fr
        backLeft.power = bl
        backRight.power = br
    }

    private fun MoveLeft(power: Double, seconds: Double) {
        setDrivePower(-power, power, -power, power)
        sleepSafe(seconds)
        stopDrive()
    }

    private fun stopDrive() {
        setDrivePower(0.0, 0.0, 0.0, 0.0)
    }

    private fun sleepSafe(seconds: Double) {
        timer.reset()
        while (opModeIsActive() && timer.seconds() < seconds) {
            updatePrismFromBall()
            telemetry.addData("pos", flywheelLeft.currentPosition)
            telemetry.addData("vel", flywheelLeft.velocity)
            telemetry.update()
            idle()
        }
    }
}
