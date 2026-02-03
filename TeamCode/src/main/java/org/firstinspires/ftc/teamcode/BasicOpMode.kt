package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import kotlin.math.abs
import kotlin.math.max
import com.qualcomm.robotcore.hardware.CRServo

@TeleOp(name = "MovementTesting_FastTurn")
class MovementTesting_FastTurn : LinearOpMode() {

    private lateinit var flywheelLeft: DcMotor
    private lateinit var flywheelRight: DcMotor
    private lateinit var intakeMotor: DcMotor
    private lateinit var intakeServo: CRServo

    private lateinit var frontLeft: DcMotor
    private lateinit var frontRight: DcMotor
    private lateinit var backLeft: DcMotor
    private lateinit var backRight: DcMotor

    private val motorPowers = DoubleArray(4)
    private val speedFactor = 1.0
    private val turnFactor = 1.4
    private val lerpFactor = 0.2

    override fun runOpMode() {
        flywheelLeft = hardwareMap.get(DcMotor::class.java, "flywheelLeft")
        flywheelRight = hardwareMap.get(DcMotor::class.java, "flywheelRight")
        intakeMotor = hardwareMap.get(DcMotor::class.java, "intakeMotor")
        intakeServo = hardwareMap.get(CRServo::class.java, "intakeServo")

        flywheelLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        flywheelRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        intakeMotor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        frontLeft = hardwareMap.get(DcMotor::class.java, "lf")
        frontRight = hardwareMap.get(DcMotor::class.java, "rf")
        backLeft = hardwareMap.get(DcMotor::class.java, "lb")
        backRight = hardwareMap.get(DcMotor::class.java, "rb")

        frontRight.direction = Direction.REVERSE
        backRight.direction = Direction.REVERSE

        frontLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        frontRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE

        waitForStart()

        while (opModeIsActive()) {
            mecanumDrive()

            val flywheelPower = if (gamepad2.a) -1.0 else -1.0
            flywheelLeft.power = flywheelPower
            flywheelRight.power = flywheelPower

            var intakePower = 0.0
            var intakePowerServo = 0.0

            if (gamepad2.b) intakePower = 0.87
            if (gamepad2.x) intakePower = -1.0
            if (gamepad2.dpad_up) intakePowerServo = 1.0
            if (gamepad2.dpad_down) intakePowerServo = 0.0

            intakeMotor.power = intakePower
            intakeServo.setPower(intakePowerServo)

            telemetry.addData("Flywheel Power", flywheelPower)
            telemetry.addData("Intake Power", intakePower)
            telemetry.update()
        }
    }

    private fun mecanumDrive() {
        val y = gamepad1.left_stick_y.toDouble() // forward/back
        val x = gamepad1.left_stick_x.toDouble()  // strafe
        val rx = -gamepad1.right_stick_x.toDouble() * turnFactor // turn boost

        val denominator = max(abs(y) + abs(x) + abs(rx), 1.0)

        motorPowers[0] = (y + x + rx) / denominator * speedFactor
        motorPowers[1] = (y - x - rx) / denominator * speedFactor
        motorPowers[2] = (y - x + rx) / denominator * speedFactor
        motorPowers[3] = (y + x - rx) / denominator * speedFactor

        frontLeft.power = lerp(frontLeft.power, motorPowers[0], lerpFactor)
        frontRight.power = lerp(frontRight.power, motorPowers[1], lerpFactor)
        backLeft.power = lerp(backLeft.power, motorPowers[2], lerpFactor)
        backRight.power = lerp(backRight.power, motorPowers[3], lerpFactor)
    }

    private fun lerp(a: Double, b: Double, t: Double): Double = a + (b - a) * t
}
