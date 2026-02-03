package org.firstinspires.ftc.teamcode.testing.parts

import com.acmerobotics.dashboard.FtcDashboard
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import org.firstinspires.ftc.teamcode.parts.SwerveModule

@TeleOp(name="SwerveModuleTest")
class SwerveModuleTest: LinearOpMode() {
    override fun runOpMode() {
        val topMotor: DcMotor = hardwareMap.get(DcMotor::class.java, "lf")
        val bottomMotor: DcMotor = hardwareMap.get(DcMotor::class.java, "rf")
        val module = SwerveModule(topMotor, bottomMotor, 145.1, 40.0/90.0)

        val dashboard: FtcDashboard? = FtcDashboard.getInstance()
        val dashboardTelemetry = dashboard!!.telemetry

        waitForStart()

        while (isStarted && !isStopRequested) {
            module.topMotor.power = gamepad1.left_stick_y.toDouble()
            module.bottomMotor.power = -gamepad1.left_stick_y.toDouble()

            dashboardTelemetry.addData("Angle", module.getAngle())
            dashboardTelemetry.addData("Top", module.topMotor.currentPosition)
            dashboardTelemetry.update()
        }
    }

}