import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor


@TeleOp(name = "TestingEverything")
class TestingEverything : LinearOpMode{
    private lateinit var leftFrontMotor: DcMotor
    private lateinit var rightFrontMotor: DcMotor
    private lateinit var leftBackMotor: DcMotor
    private lateinit var rightBackMotor: DcMotor

    override fun runOpMode() {
        leftFrontMotor = hardwareMap.get(DcMotor::class.java, "leftFrontMotor")
        rightFrontMotor = hardwareMap.get(DcMotor::class.java, "rightFrontMotor")
        leftBackMotor = hardwareMap.get(DcMotor::class.java, "leftBackMotor")
        rightBackMotor = hardwareMap.get(DcMotor::class.java, "rightBackMotor")

        waitForStart()

        while(opModeIsActive()) {

        }
    }
}