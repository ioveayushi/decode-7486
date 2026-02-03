package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import kotlin.math.abs

@TeleOp(name = "MecanumDrive")
class MecanumDrive : LinearOpMode() {

    private lateinit var leftFrontMotor: DcMotor
    private lateinit var rightFrontMotor: DcMotor
    private lateinit var leftBackMotor : DcMotor
    private lateinit var rightBackMotor: DcMotor

    override fun runOpMode() {
        leftFrontMotor = hardwareMap.get(DcMotor::class.java, "leftFrontMotor")
        rightFrontMotor = hardwareMap.get(DcMotor::class.java, "rightFrontMotor")
        //leftBackMotor = hardwareMap.get(DcMotor::class.java, "leftBackMotor")
       // rightBackMotor = hardwareMap.get(DcMotor::class.java, "rightBackMotor")

        leftFrontMotor.direction = Direction.REVERSE
        leftBackMotor.direction = Direction.REVERSE

        waitForStart()

        while (opModeIsActive()) {
            val y = -gamepad1.left_stick_y.toDouble()
            val x = gamepad1.left_stick_x.toDouble()
            val rx = gamepad1.right_stick_x.toDouble()

            val denominator = maxOf(abs(y) + abs(x) + abs(rx), 1.0)

            leftFrontMotor.power = (y + x + rx) / denominator
            leftBackMotor.power = (y - x + rx) / denominator
            rightFrontMotor.power = (y - x - rx) / denominator
            rightBackMotor.power = (y + x - rx) / denominator

            telemetry.update()
        }
    }
}
