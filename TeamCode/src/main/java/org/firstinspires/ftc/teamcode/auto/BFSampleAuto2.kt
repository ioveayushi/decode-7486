package org.firstinspires.ftc.teamcode.auto

import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.Pose2d
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.Vector2d
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.supers.Robot

@Autonomous(name = "BF Sample 2")
class BFSampleAuto2 : LinearOpMode() {
    lateinit var r: Robot
    override fun runOpMode() {
        r = Robot(this, auto = true, Pose2d(Vector2d(36.00, 65.00), Math.toRadians(-90.00)))

        waitForStart()

        runBlocking(
            r.drive.actionBuilder(r.startPose)
                .splineTo(Vector2d(55.00, 55.00), Math.toRadians(45.00))
                .afterDisp(1.0, r.ArmToHighBasket())
                .waitSeconds(3.5)
                .build()
        )

        // Drop first block
        highBasketBlock()

        // 1st pickup
        runBlocking(
            r.drive.actionBuilder(r.drive.localizer.pose)
                .setReversed(true)
                .strafeTo(Vector2d(36.00, 55.00))
                .setReversed(false)
                .splineTo(Vector2d(50.50, 43.00), Math.toRadians(270.00))
                .build()
        )

        pickupBlock()

        runBlocking(
            r.drive.actionBuilder(r.drive.localizer.pose)
                .splineTo(Vector2d(36.00, 48.00), Math.toRadians((45.00)))
                .afterDisp(1.0, r.ArmToHighBasket())
                .afterTime(0.5, r.SlideToHome())
                .splineTo(Vector2d(53.00, 53.00), Math.toRadians(45.00))
                .build()
        )

        runBlocking(r.ArmToHighBasket())
        sleep(1500)
        highBasketBlock()

        // Park
        runBlocking(
            r.drive.actionBuilder(r.drive.localizer.pose)
                .setReversed(true)
                .splineTo(Vector2d(36.00, 36.00), Math.toRadians(-90.00))
                .afterDisp(5.0, ParallelAction(r.SweeperOff(), r.ArmToHome(), r.SlideToHome()))
                .splineTo(Vector2d(25.00, -14.00), Math.toRadians(180.00))
                .build()
        )
    }

    fun highBasketBlock() {
        runBlocking(r.WorkingLights())
        runBlocking(r.SlideExtend())
        runBlocking(r.WristDown())
        sleep(1000)
        runBlocking(r.WristStop())
        runBlocking(r.SweeperOut())
        sleep(500)
        runBlocking(r.SweeperOff())
        runBlocking(r.WristUp())
        sleep(1000)
        runBlocking(r.WristStop())
        runBlocking(r.SlideToHome())
        runBlocking(r.ArmToHome())
        runBlocking(r.GoodLights())
    }

    fun pickupBlock() {
        runBlocking(r.WorkingLights())
        runBlocking(r.ArmToPickup())
        sleep(500)
        runBlocking(r.SlideToPickup())
        sleep(500)
        runBlocking(r.WristDown())
        sleep(750)
        runBlocking(r.WristStop())
        runBlocking(r.SweeperIn())
        sleep(500)
        runBlocking(r.SweeperOff())
        runBlocking(r.WristUp())
        sleep(750)
        runBlocking(r.WristStop())
        runBlocking(r.GoodLights())
    }
}