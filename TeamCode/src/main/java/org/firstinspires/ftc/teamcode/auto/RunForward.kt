package org.firstinspires.ftc.teamcode.auto

import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.supers.Robot
import org.firstinspires.ftc.teamcode.util.lerp
import kotlin.math.abs
import kotlin.math.max

@Autonomous(name = "Run Forward")
class RunForward: LinearOpMode() {
    lateinit var r: Robot
    private var speedFactor: Double = 0.8
    private var motorPowers: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0, 0.0)

    override fun runOpMode() {
        r = Robot(this, true)

        waitForStart()

        runBlocking(r.ArmToSecondBar())
        sleep(2000)
        mecanumDrive(0.8, 0.0, 0.0)
        sleep(2000)

        mecanumDrive(0.0, 0.0, 0.0)
        for (i in 0..3 step 1) {
            r.motors[i].power = 0.0
        }
    }

    private fun mecanumDrive(ly: Double, lx: Double, rx: Double) {
        val denominator: Double = max(abs(ly) + abs(lx) + abs(rx), 1.0)

        motorPowers[0] = (-ly + lx + rx) / denominator * speedFactor
        motorPowers[1] = (-ly - lx + rx) / denominator * speedFactor
        motorPowers[2] = (-ly - lx - rx) / denominator * speedFactor
        motorPowers[3] = (-ly + lx - rx) / denominator * speedFactor

        for (i in 0..3 step 1) {
            r.motors[i].power = motorPowers[i]
        }
    }
}