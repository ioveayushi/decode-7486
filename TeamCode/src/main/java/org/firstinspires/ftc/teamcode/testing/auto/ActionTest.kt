//package org.firstinspires.ftc.teamcode.autos
//
//import com.acmerobotics.roadrunner.Pose2d
//import com.acmerobotics.roadrunner.Action
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
//import org.firstinspires.ftc.teamcode.roadRunner.MecanumDrive
//
//@Autonomous(name = "AutoTest", group = "Auto")
//class ActionTest : LinearOpMode() {
//
//    private fun runBlocking(action: Action) {
//        var running = true
//        while (opModeIsActive() && running && !Thread.currentThread().isInterrupted) {
//            running = action.run(com.acmerobotics.dashboard.telemetry.TelemetryPacket())
//        }
//    }
//
//    override fun runOpMode() {
//        val startPose = Pose2d(0.0, 0.0, 0.0)
//        val drive = MecanumDrive(hardwareMap, startPose)
//
//        waitForStart()
//        if (isStopRequested) return
//
//        val action = drive.actionBuilder(startPose)
//            .lineToX(24.0)
//            .turn(Math.toRadians(90.0))
//            .lineToY(30.0)
//            .build()
//
//        runBlocking(action)
//    }
//}
