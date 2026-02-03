package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.AnalogInput
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import com.qualcomm.robotcore.hardware.PwmControl
import com.qualcomm.robotcore.hardware.ServoImplEx
import kotlin.math.abs

@TeleOp(name = "BasicOpModeButItsManual")
class BasicOpModeButItsManual : LinearOpMode() {

    private lateinit var flywheelLeft: DcMotor

    private lateinit var frontLeft: DcMotor
    private lateinit var frontRight: DcMotor
    private lateinit var backLeft: DcMotor
    private lateinit var backRight: DcMotor

    private lateinit var wheelServo: CRServo

    private lateinit var spindexer: CRServo
    private lateinit var spindexerAnalog: AnalogInput

    private lateinit var prism: ServoImplEx
    private val prismColorsUs = intArrayOf(1050, 1200, 1350, 1500, 1650, 1800, 1940)
    private var prismIndex = 0
    private var prismTimer = 0.0
    private val prismStepTime = 0.35

    private val kF = 1.0 / 6000.0
    private val kP = 0.0085
    private val kI = 0.0
    private val kD = 0.0048
    private val TICKS_PER_REV = 28.0

    private var lastRightBumper = false
    private var lastLeftBumper = false

    private var lastLeftPos = 0
    private var lastTime = 0L
    private var integral = 0.0

    private val spdxTargetsV = doubleArrayOf(
        0.024,
        1.106,
        2.222
    )

    private val SPDX_V_MIN = 0.024
    private val SPDX_V_MAX = 3.020
    private val SPDX_V_RANGE = SPDX_V_MAX - SPDX_V_MIN

    private val SPDX_DIR = 1.0

    private fun wrappedErr(target: Double, current: Double): Double {
        val c = current - SPDX_V_MIN
        val t = target - SPDX_V_MIN
        var e = t - c
        if (e > SPDX_V_RANGE / 2.0) e -= SPDX_V_RANGE
        if (e < -SPDX_V_RANGE / 2.0) e += SPDX_V_RANGE
        return e
    }

    private var spdxIndex = 0
    private var spdxMoving = false
    private var spdxMoveTimer = 0.0

    private val spdxTolV = 0.03
    private val spdxMaxPower = 0.35
    private val spdxKp = 0.8
    private val spdxTimeoutS = 1.2

    private var lastErr = 0.0

    override fun runOpMode() {

        flywheelLeft = hardwareMap.get(DcMotor::class.java, "flywheelLeft")
        wheelServo = hardwareMap.get(CRServo::class.java, "intk")

        spindexer = hardwareMap.get(CRServo::class.java, "spdx")
        spindexerAnalog = hardwareMap.get(AnalogInput::class.java, "axon")

        prism = hardwareMap.get(ServoImplEx::class.java, "prism")
        prism.pwmRange = PwmControl.PwmRange(500.0, 2500.0)
        prism.position = ((prismColorsUs[prismIndex] - 500) / 2000.0).coerceIn(0.0, 1.0)

        flywheelLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        flywheelLeft.direction = Direction.REVERSE
        flywheelLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE

        frontLeft = hardwareMap.get(DcMotor::class.java, "lf")
        frontRight = hardwareMap.get(DcMotor::class.java, "rf")
        backLeft = hardwareMap.get(DcMotor::class.java, "lb")
        backRight = hardwareMap.get(DcMotor::class.java, "rb")

        frontLeft.direction = Direction.REVERSE
        backLeft.direction = Direction.REVERSE
        frontRight.direction = Direction.FORWARD
        backRight.direction = Direction.FORWARD

        waitForStart()
        lastTime = System.nanoTime()

        while (opModeIsActive()) {

            val now = System.nanoTime()
            val dt = (now - lastTime) / 1e9
            lastTime = now

            val y = -gamepad1.left_stick_y.toDouble()
            val x = gamepad1.left_stick_x.toDouble()
            val rx = gamepad1.right_stick_x.toDouble()

            val denominator = maxOf(abs(y) + abs(x) + abs(rx), 1.0)

            val fl = (y - x + rx) / denominator
            val bl = (y + x + rx) / denominator
            val fr = (y - x - rx) / denominator
            val br = (y + x - rx) / denominator

            val drivespeed = 0.83
            frontLeft.power = fl * drivespeed
            backLeft.power = bl * drivespeed
            frontRight.power = fr * drivespeed
            backRight.power = br * drivespeed

            prismTimer += dt
            if (prismTimer >= prismStepTime) {
                prismTimer = 0.0
                prismIndex = (prismIndex + 1) % prismColorsUs.size
                prism.position = ((prismColorsUs[prismIndex] - 500) / 2000.0).coerceIn(0.0, 1.0)
            }

            if (dt > 0.0 && dt < 0.1) {
                val leftPos = flywheelLeft.currentPosition
                val leftRPS = ((leftPos - lastLeftPos) / dt) / TICKS_PER_REV
                lastLeftPos = leftPos

                val currentRPM = kotlin.math.abs(leftRPS) * 60.0
                val targetRPM = 6000.0

                val error = targetRPM - currentRPM
                integral += error * dt

                val ff = kF * targetRPM
                val pid = kP * error + kI * integral + kD * 0.0

                var output = ff + pid
                val maxPower = 0.70
                output = output.coerceIn(0.0, maxPower)
                flywheelLeft.power = -output
            }

            if (gamepad1.x) flywheelLeft.power = 0.0

            var wheelServoPower = 0.0
            if (gamepad2.y) wheelServoPower = -1.0
            if (gamepad2.a) wheelServoPower = 1.0
            wheelServo.power = wheelServoPower

            val rightBumper = gamepad2.right_bumper
            val leftBumper = gamepad2.left_bumper

            if (rightBumper && !lastRightBumper && !spdxMoving) {
                spdxIndex = (spdxIndex + 1) % 3
                spdxMoving = true
                spdxMoveTimer = 0.0
                lastErr = 0.0
            }

            if (leftBumper && !lastLeftBumper && !spdxMoving) {
                spdxIndex = (spdxIndex + 2) % 3
                spdxMoving = true
                spdxMoveTimer = 0.0
                lastErr = 0.0
            }

            lastRightBumper = rightBumper
            lastLeftBumper = leftBumper

            val v = spindexerAnalog.voltage
            val targetV = spdxTargetsV[spdxIndex]
            val err = wrappedErr(targetV, v)

            if (spdxMoving) {
                spdxMoveTimer += dt

                val crossed = (lastErr != 0.0) && (err * lastErr < 0.0)
                lastErr = err

                if (abs(err) <= spdxTolV || crossed) {
                    spindexer.power = 0.0
                    spdxMoving = false
                } else if (spdxMoveTimer >= spdxTimeoutS) {
                    spindexer.power = 0.0
                    spdxMoving = false
                } else {
                    val pwr = (spdxKp * err).coerceIn(-spdxMaxPower, spdxMaxPower)
                    spindexer.power = pwr * SPDX_DIR
                }
            } else {
                spindexer.power = 0.0
            }

            telemetry.addData("Spdx", spdxIndex)
            telemetry.addData("Voltage", "%.3f", v)
            telemetry.addData("Target Voltage", "%.3f", targetV)
            telemetry.addData("Prism", prismIndex)
            telemetry.update()
        }
    }
}
