package org.firstinspires.ftc.teamcode.testing.auto

import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.SleepAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.supers.Robot

@Autonomous(name = "Action Test")
@Config
class ActionTest: LinearOpMode() {
    lateinit var r: Robot
    var wristDownTime: Int = 1000

    override fun runOpMode() {
        r = Robot(this, auto = true)

        waitForStart()

        runBlocking(r.ArmToPickup())
        sleep(1000)
        runBlocking(r.WristDown())
        sleep(wristDownTime.toLong())
        runBlocking(r.WristStop())
        runBlocking(r.SweeperIn())
        sleep(500)
        runBlocking(r.SweeperOff())
        runBlocking(r.WristUp())
        sleep(wristDownTime.toLong())
        runBlocking(r.WristStop())
    }
}