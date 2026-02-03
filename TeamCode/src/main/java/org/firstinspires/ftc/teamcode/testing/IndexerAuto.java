package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.TouchSensor;
import org.firstinspires.ftc.robotcore.external.JavaUtil;

@TeleOp

public class IndexerAuto extends LinearOpMode {
    int[] full;
    // 0 is empty 1 is full
    int[] ballColor;
    // 0 is no ball 1 is green 2 is purple
    int slot;
    NormalizedColorSensor colorSensor;
    CRServo servo;
    CRServo intake;
    TouchSensor touchSensor;
    double hue;
    public void runOpMode()
    {
        waitForStart();
        full = new int[3];
        ballColor = new int[3];
        slot = 1;
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "cs");
        servo = hardwareMap.get(CRServo.class, "spdx");
        touchSensor = hardwareMap.get(TouchSensor.class, "mag");
        intake = hardwareMap.get(CRServo.class, "intk");
        //intake servo intk
        while (opModeIsActive()) {
            NormalizedRGBA colors = colorSensor.getNormalizedColors();
            hue = JavaUtil.colorToHue(colors.toColor());
            if(full[0]== 1 && full[1] == 1 && full[2] == 1)
            {
                telemetry.addData("Full: ", "Yes");
                intake.setPower(0.0);
            }
            else{
                intake.setPower(-1.0);
                telemetry.addData("Full: ", "No");

                if (hue >= 90 && hue < 150) { //green
                    full[slot] = 1; // sets slot to full
                    ballColor[slot] = 2; //sets slot color to green since sensor detected green
                    //rotate till next magnet
                    servo.setPower(1.0); // starts rotation

                    if (touchSensor.isPressed()) //touch = false
                    {
                        servo.setPower(0.0); // stops servo when magnet

                    }


                    if (slot >= 2) {
                        slot = 0; // stops slot from going over 3
                    }
                    else {
                        slot++; //increases slot number after rotation
                    }
                } else if (hue >= 225 && hue < 350) { //purple
                    full[slot] = 1; // sets slot to full
                    ballColor[slot] = 2; //sets slot color to purple since sensor detected purple
                    //rotate till next magnet
                    servo.setPower(1.0); // starts rotation
                    if (touchSensor.isPressed())  //touch = false
                    {
                        servo.setPower(0.0); // stops servo when magnet

                    }
                    if (slot >= 2) {
                        slot = 0; // stops slot from going over 3
                    }
                    else {
                        slot++; //increases slot number after rotation
                    }
                }
                telemetry.addData("Hue", hue);
                telemetry.addData("slot", slot);
                telemetry.addData("Touch Sensor", touchSensor.isPressed());
                telemetry.update();


            }
        }



    }

}