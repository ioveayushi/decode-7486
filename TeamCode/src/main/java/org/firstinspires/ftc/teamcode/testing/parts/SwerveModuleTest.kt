package org.firstinspires.ftc.teamcode.testing.parts

import com.acmerobotics.dashboard.FtcDashboard
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import org.firstinspires.ftc.teamcode.parts.SwerveModule

@TeleOp(name="SwerveModuleTest")
class SwerveModuleTest: LinearOpMode() {
    override fun runOpMode() {
        val topMotor: DcMotor = hardwareMap.get(DcMotor::class.java, "one")
        val bottomMotor: DcMotor = hardwareMap.get(DcMotor::class.java, "two")
        val module = SwerveModule(topMotor, bottomMotor, 384.5, 15.0/70.0)
       // module.setAngle(90.0)
        waitForStart()

        while (isStarted && !isStopRequested) {
           // module.targetAngleTicks = 200
            module.topMotor.power = gamepad1.left_stick_y.toDouble()
            module.bottomMotor.power = gamepad1.right_stick_y.toDouble()

            telemetry.addData("Angle", module.getAngle())
            telemetry.addData("Top", module.topMotor.currentPosition)
            telemetry.addData("ticks", module.targetAngleTicks)
            telemetry.addData("motor one", module.topMotor.power)
            telemetry.addData("motor one position", module.topMotor.currentPosition)
            telemetry.addData("motor two position", module.bottomMotor.currentPosition)
            telemetry.addData("motor two", module.bottomMotor.power)
            telemetry.addData("Angle Ticks", topMotor.currentPosition - bottomMotor.currentPosition)
            telemetry.update()
          //  module.update()
        }
    }

}
