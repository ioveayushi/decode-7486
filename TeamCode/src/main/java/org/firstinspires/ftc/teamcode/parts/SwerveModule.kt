package org.firstinspires.ftc.teamcode.parts

import com.arcrobotics.ftclib.kotlin.extensions.util.clamp
import com.qualcomm.robotcore.hardware.DcMotor
import org.firstinspires.ftc.teamcode.util.clampf
import kotlin.math.floor
import kotlin.math.sign

class SwerveModule(val topMotor: DcMotor, val bottomMotor: DcMotor, private val ppr: Double, private val totalRatio: Double) {
    var targetAngleTicks: Int = getAngleTicks()
    var power: Double = 0.0

    init {
        topMotor.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        topMotor.mode = DcMotor.RunMode.RUN_USING_ENCODER

        bottomMotor.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        bottomMotor.mode = DcMotor.RunMode.RUN_USING_ENCODER
    }

    fun getAngle(): Double {
        val ticks = getAngleTicks()
        val degreesPerTick = 360.0 / (ppr * totalRatio)
        return ticks * degreesPerTick
    }

    fun rotate(delta: Double) {
        targetAngleTicks = angleToTicks(delta) + getAngleTicks()
    }

    fun setAngle(angle: Double) {
        targetAngleTicks = angleToTicks(angle)
    }

    private fun getAngleTicks(): Int {
        return topMotor.currentPosition - bottomMotor.currentPosition
    }

    private fun angleToTicks(angle: Double): Int {
        val ticksPerDegree = (ppr * totalRatio) / 360.0
        return (angle * ticksPerDegree).toInt()
    }

    private fun getRotationCount(): Int {
        return floor(getAngle()).toInt()
    }

    private fun angleDifference(angle1: Double, angle2: Double): Double {
        val diff: Double = (angle2 - angle1 + 0.5) - getRotationCount() - 180

        return if (diff < -180) {
            diff + 360
        } else {
            diff
        }
    }

    fun update() {
        val errorTicks = targetAngleTicks - getAngleTicks()

        val kP = 0.005
        var motorPower = errorTicks * kP

        val minPower = 0.05
        if (motorPower > 0) {
            motorPower = motorPower.clamp(minPower, 1.0)
        } else {
            motorPower = motorPower.clamp(-1.0, -minPower)
        }

        topMotor.power = motorPower
        bottomMotor.power = -motorPower
    }
}
