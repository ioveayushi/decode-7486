package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor

@TeleOp(name = "MecanumDrive")
class MecanumDriveMyEdition : LinearOpMode() {

    private lateinit var leftFrontMotor : DcMotor
    private lateinit var rightFrontMotor : DcMotor
    private lateinit var leftBackMotor : DcMotor
    private lateinit var rightBackMotor : DcMotor

    override fun runOpMode() {
        leftFrontMotor = hardwareMap.get(DcMotor::class.java, "left front motor")
        rightFrontMotor = hardwareMap.get(DcMotor::class.java, "right front motor")
        leftBackMotor = hardwareMap.get(DcMotor::class.java, "left back motor")
        rightBackMotor = hardwareMap.get(DcMotor::class.java, "right back motor")

        waitForStart()

        while(opModeIsActive()) {

            val y: Double = -gamepad1.left_stick_y.toDouble()
            val x: Double = gamepad1.left_stick_x.toDouble()
            val rx: Double = gamepad1.right_stick_x.toDouble()

            var denominator : Double = Math.abs(y) + Math.abs(x) + Math.abs(rx)
            if (denominator < 1.0) {
                denominator = 1.0
            }

            leftFrontMotor.setPower((y + x + rx)/denominator)
            leftBackMotor.setPower((y - x + rx)/denominator)
            rightFrontMotor.setPower((y - x - rx)/denominator)
            rightBackMotor.setPower((y + x - rx)/denominator)
        }
    }

}