package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.roadRunner.GoBildaPinpointDriver
import kotlin.math.sqrt

@TeleOp(name = "Pinpoint_Offsets_Test")
class Pinpoint_Offsets_Test : OpMode() {

    private lateinit var pinpoint: GoBildaPinpointDriver

    private var lastA = false
    private var zeroXmm = 0.0
    private var zeroYmm = 0.0

    private fun mmToIn(mm: Double) = mm / 25.4

    override fun init() {
        pinpoint = hardwareMap.get(GoBildaPinpointDriver::class.java, "pinpoint")

        pinpoint.setOffsets(-84.0, -368.0)

        pinpoint.resetPosAndIMU()
        pinpoint.update()

        val p = pinpoint.position
        zeroXmm = p.getX(DistanceUnit.MM)
        zeroYmm = p.getY(DistanceUnit.MM)

        telemetry.addLine("A = re-zero")
        telemetry.update()
    }

    override fun loop() {
        pinpoint.update()
        val p = pinpoint.position

        val a = gamepad1.a
        if (a && !lastA) {
            pinpoint.resetPosAndIMU()
            pinpoint.update()
            val p2 = pinpoint.position
            zeroXmm = p2.getX(DistanceUnit.MM)
            zeroYmm = p2.getY(DistanceUnit.MM)
        }
        lastA = a

        val xMm = p.getX(DistanceUnit.MM)
        val yMm = p.getY(DistanceUnit.MM)
        val headingDeg = p.getHeading(AngleUnit.DEGREES)

        val relXmm = xMm - zeroXmm
        val relYmm = yMm - zeroYmm
        val distFromZeroMm = sqrt(relXmm * relXmm + relYmm * relYmm)

        telemetry.addData("x_mm", "%.1f", xMm)
        telemetry.addData("y_mm", "%.1f", yMm)
        telemetry.addData("heading_deg", "%.1f", headingDeg)

        telemetry.addData("relX_in", "%.2f", mmToIn(relXmm))
        telemetry.addData("relY_in", "%.2f", mmToIn(relYmm))
        telemetry.addData("distFromZero_in", "%.2f", mmToIn(distFromZeroMm))
        telemetry.update()
    }
}
