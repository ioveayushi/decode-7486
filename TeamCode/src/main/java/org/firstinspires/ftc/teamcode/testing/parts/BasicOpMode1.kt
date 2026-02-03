package org.firstinspires.ftc.teamcode

import android.graphics.Color
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.AnalogInput
import com.qualcomm.robotcore.hardware.ColorSensor
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import com.qualcomm.robotcore.hardware.DistanceSensor
import com.qualcomm.robotcore.hardware.NormalizedColorSensor
import com.qualcomm.robotcore.hardware.PwmControl
import com.qualcomm.robotcore.hardware.ServoImplEx
import com.qualcomm.robotcore.hardware.TouchSensor
import kotlin.math.abs
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit

@TeleOp(name = "BasicOpMode1")
class BasicOpMode1 : LinearOpMode() {

    private lateinit var flywheelLeft: DcMotor
    private lateinit var frontLeft: DcMotor
    private lateinit var frontRight: DcMotor
    private lateinit var backLeft: DcMotor
    private lateinit var backRight: DcMotor
    private lateinit var wheelServo: CRServo

    private lateinit var spindexer: CRServo
    private lateinit var spindexerAnalog: AnalogInput
    private lateinit var spdxColor: ColorSensor
    private lateinit var spdxDist: DistanceSensor
    private lateinit var spdxNorm: NormalizedColorSensor
    private lateinit var mag: TouchSensor

    private lateinit var prism: ServoImplEx
    private lateinit var flyLight: ServoImplEx
    private val prismColorsUs = intArrayOf(1050, 1200, 1350, 1500, 1650, 1800, 1940)
    private val prismGreenIndex = 2
    private val prismPurpleIndex = 5
    private val prismRedIndex = 0
    private val flySteps = intArrayOf(0, 1, 3, 4, 6)
    private fun usToPos(us: Int): Double { return ((us - 500) / 2000.0).coerceIn(0.0, 1.0) }

    private val kF = 1 / 6000.0
    private val kP = 0.0085
    private val kI = 0.0
    private val kD = 0.0048
    private val TICKS_PER_REV = 28.0
    private var speed = 0.0
    private var currentRPM = 0.0
    private var lastLeftPos = 0
    private var integral = 0.0
    private var prevWheelServoPower = 0.0
    private var flywheelOn = true
    private var targetRPM = 6000.0
    private val rpmStep = 250.0
    private val minRPM = 4000.0
    private val maxRPM = 7000.0
    private var lastDpadUp = false
    private var lastDpadDown = false
    private var lastFeedTime = -999.0

    private var lastRightBumper = false
    private var lastLeftBumper = false

    private var lastTime = 0L

    private var spdxIndex = 0
    private var spdxMoving = false
    private var spdxMoveTimer = 0.0
    private var spdxBrakeTimer = 0.0
    private var spdxDir = 1
    private var spdxStage = 0

    private val spdxSpinPower = 0.18
    private val spdxTimeout = 0.85
    private val spdxBrakePower = 0.28
    private val spdxBrakeTime = 0.08

    private var magStable = false
    private var magDebounceTimer = 0.0
    private val magDebounceS = 0.006

    private var totalTime = 0.0

    private var ballPresent = false
    private var hueFilt = 0f

    private fun startSpdxMove(dir: Int) {
        if (spdxMoving) return
        spdxDir = if (dir >= 0) 1 else -1
        spdxMoving = true
        spdxMoveTimer = 0.0
        spdxBrakeTimer = 0.0
        val startPressed = mag.isPressed
        spdxStage = if (startPressed) 0 else 1
    }

    override fun runOpMode() {

        flywheelLeft = hardwareMap.get(DcMotor::class.java, "flywheel")
         wheelServo = hardwareMap.get(CRServo::class.java, "intk")

        spindexer = hardwareMap.get(CRServo::class.java, "spdx")
         spindexerAnalog = hardwareMap.get(AnalogInput::class.java, "axen")
        spdxColor = hardwareMap.get(ColorSensor::class.java, "cs")
        spdxDist = hardwareMap.get(DistanceSensor::class.java, "cs")
        spdxNorm = hardwareMap.get(NormalizedColorSensor::class.java, "cs")

        mag = hardwareMap.get(TouchSensor::class.java, "mag")

        prism = hardwareMap.get(ServoImplEx::class.java, "prism")
        prism.pwmRange = PwmControl.PwmRange(500.0, 2500.0)
        // flyLight = hardwareMap.get(ServoImplEx::class.java, "pcl")
        // flyLight.pwmRange = PwmControl.PwmRange(500.0, 2500.0)

        flywheelLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        flywheelLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        flywheelLeft.direction = Direction.REVERSE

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

        prism.position = usToPos(prismColorsUs[prismRedIndex])

        waitForStart()

        lastTime = System.nanoTime()
        totalTime = 0.0
        magStable = mag.isPressed

        while (opModeIsActive()) {

            val now = System.nanoTime()
            val dt = (now - lastTime) / 1e9
            lastTime = now
            if (dt <= 0.0 || dt >= 0.2) continue
            totalTime += dt

            val magRaw = mag.isPressed
            if (magRaw != magStable) {
                magDebounceTimer += dt
                if (magDebounceTimer >= magDebounceS) {
                    magStable = magRaw
                    magDebounceTimer = 0.0
                }
            } else {
                magDebounceTimer = 0.0
            }
            val magPressed = magStable

            val dpadUp = gamepad1.dpad_up
            val dpadDown = gamepad1.dpad_down
            if (dpadUp && !lastDpadUp) { targetRPM = (targetRPM + rpmStep).coerceAtMost(maxRPM); integral = 0.0 }
            if (dpadDown && !lastDpadDown) { targetRPM = (targetRPM - rpmStep).coerceAtLeast(minRPM); integral = 0.0 }
            lastDpadUp = dpadUp
            lastDpadDown = dpadDown

            val y = -gamepad1.left_stick_y.toDouble()
            val x = gamepad1.left_stick_x.toDouble()
            val rx = gamepad1.right_stick_x.toDouble()
            val denominator = maxOf(abs(y) + abs(x) + abs(rx), 1.0)
            val fl = (y + x + rx) / denominator
            val bl = (y + x - rx) / denominator
            val fr = (y - x - rx) / denominator
            val br = (y - x + rx) / denominator
            val drivespeed = 1.0
            frontLeft.power = fl * drivespeed
            backLeft.power = bl * drivespeed
            frontRight.power = fr * drivespeed
            backRight.power = br * drivespeed

            if (gamepad1.x) { flywheelLeft.power = 0.0; flywheelOn = false } else { flywheelOn = true }

            if (flywheelOn) {
                val leftPos = flywheelLeft.currentPosition
                val leftRPS = ((leftPos - lastLeftPos) / dt) / TICKS_PER_REV
                lastLeftPos = leftPos
                currentRPM = abs(leftRPS) * 60.0
                val error = targetRPM - currentRPM
                integral += error * dt
                val ff = kF * targetRPM
                val pid = kP * error + kI * integral + kD * 0.0
                var output = ff + pid
                val maxPower = 0.70
                output = output.coerceIn(0.0, maxPower)
                flywheelLeft.power = -output
                speed = output
                val ratio = (currentRPM / targetRPM).coerceIn(0.0, 1.05)
            }

            var wheelServoPower = 0.0
            if (gamepad2.y) wheelServoPower = -1.0
            if (gamepad2.a) wheelServoPower = 1.0
            wheelServo.power = wheelServoPower
            if (wheelServoPower != 0.0 || prevWheelServoPower != 0.0) { lastFeedTime = totalTime }
            prevWheelServoPower = wheelServoPower

            val distCm = spdxDist.getDistance(DistanceUnit.CM)
            val distValid = distCm.isFinite() && distCm > 0.0
            val aa = (spdxNorm.normalizedColors.alpha.coerceIn(0f, 1f) * 255f).toInt()

            val rr = spdxColor.red()
            val gg = spdxColor.green()
            val bb = spdxColor.blue()

            val hsv = FloatArray(3)
            Color.RGBToHSV(rr, gg, bb, hsv)
            val hue = hsv[0]
            val sat = hsv[1]
            val value = hsv[2]

            val inDist = 3.4
            val outDist = 4.3
            val inAlpha = 28
            val outAlpha = 18

            val closeNow = distValid && distCm < inDist
            val farNow = !distValid || distCm > outDist

            ballPresent = if (!ballPresent) {
                closeNow && aa > inAlpha
            } else {
                !(farNow || aa < outAlpha)
            }

            val hueValid = ballPresent && aa >= inAlpha && sat >= 0.12f && value >= 0.12f
            if (hueValid) {
                hueFilt = 0.8f * hueFilt + 0.2f * hue.toFloat()
            } else {
                hueFilt = hue.toFloat()
            }
            val ballColor = if (!hueValid) {
                "unknown"
            } else if (hueFilt >= 190f) {
                "purple"
            } else {
                "green"
            }

            prism.position = usToPos(
                prismColorsUs[
                    if (!ballPresent) prismRedIndex
                    else if (ballColor == "green") prismGreenIndex
                    else prismPurpleIndex
                ]
            )

            val rightBumper = gamepad2.right_bumper
            val leftBumperBtn = gamepad2.left_bumper

            if (rightBumper && !lastRightBumper) {
                startSpdxMove(1)
            }
            if (leftBumperBtn && !lastLeftBumper) {
                startSpdxMove(-1)
            }

            lastRightBumper = rightBumper
            lastLeftBumper = leftBumperBtn

            if (spdxMoving) {

                if (spdxStage != 2) spdxMoveTimer += dt

                if (spdxStage == 0) {
                    spindexer.power = spdxSpinPower * spdxDir
                    if (!magPressed) {
                        spdxStage = 1
                        spdxMoveTimer = 0.0
                    }
                    if (spdxMoveTimer >= 0.35) {
                        spdxStage = 1
                        spdxMoveTimer = 0.0
                    }

                } else if (spdxStage == 1) {
                    spindexer.power = spdxSpinPower * spdxDir
                    if (magPressed) {
                        spdxStage = 2
                        spdxBrakeTimer = 0.0
                    }
                    if (spdxMoveTimer >= spdxTimeout) {
                        spdxStage = 2
                        spdxBrakeTimer = 0.0
                    }

                } else {
                    spdxBrakeTimer += dt
                    spindexer.power = -spdxBrakePower * spdxDir
                    if (spdxBrakeTimer >= spdxBrakeTime) {
                        spindexer.power = 0.0
                        spdxMoving = false
                        spdxIndex = (spdxIndex + spdxDir + 3) % 3
                    }
                }

            } else {
                spindexer.power = 0.0
            }

            telemetry.addData("distCm", distCm)
            telemetry.addData("alpha", aa)
            telemetry.addData("rgb", "${rr} ${gg} ${bb}")
            telemetry.addData("hue", hue)
            telemetry.addData("hueFilt", hueFilt)
            telemetry.addData("ballPresent", ballPresent)
            telemetry.addData("ballColor", ballColor)
            telemetry.addData("spdxMoving", spdxMoving)
            telemetry.addData("spdxStage", spdxStage)
            telemetry.addData("spdxDir", spdxDir)
            telemetry.update()
        }
    }
}
