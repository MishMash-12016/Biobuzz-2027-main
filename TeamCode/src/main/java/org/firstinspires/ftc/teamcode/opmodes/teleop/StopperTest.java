package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.subsystems.ballstopper.BallStopperConstants;

import java.util.Locale;

/**
 * תוכנית כיול למעצור הכדורים (לא למשחק): מוצאים את מיקום הסרבו במצב סגור ובמצב פתוח.
 * לא משתמשת ב-Robot, ולכן צריך רק את הסרבו stopper ב-config.
 *
 * זהירות: בלחיצה על A, LB או RB הסרבו קופץ למיקום במהירות מלאה. להרחיק ידיים.
 *
 *   A (איקס)            – הפעלת הסרבו במיקום שעל המסך
 *   B (עיגול)           – שחרור הסרבו (עצירה). ללחוץ אם הוא נלחץ למשהו ומזמזם
 *   חץ ימינה / שמאלה    – צעד גדול (0.01)
 *   חץ למעלה / למטה     – צעד עדין (0.002)
 *   X (ריבוע)           – שמירת המיקום הנוכחי כ"סגור" (הכדורים נעצרים לפני השוטר)
 *   Y (משולש)           – שמירת המיקום הנוכחי כ"פתוח" (הכדורים עוברים חופשי)
 *   LB (L1) / RB (R1)   – מעבר ל"סגור" / ל"פתוח", כדי לבדוק את שניהם
 *
 * השמירה משפיעה מיד גם על שאר התוכניות, אבל רק עד שהרובוט נכבה.
 * כדי שהערכים יישארו מעתיקים את שתי השורות מהמסך ל-BallStopperConstants.
 */
@TeleOp(name = "Stopper Test", group = "Tuning")
public class StopperTest extends LinearOpMode {

    private static final double BIG_STEP = 0.01;
    private static final double SMALL_STEP = 0.002;

    @Override
    public void runOpMode() {
        ServoImplEx servo = hardwareMap.get(ServoImplEx.class, BallStopperConstants.STOPPER_SERVO);
        servo.setDirection(BallStopperConstants.STOPPER_DIRECTION);

        telemetry.addLine("הסרבו לא יזוז עד שלוחצים A (איקס) אחרי ▶");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        boolean running = false;
        double position = BallStopperConstants.STOPPER_CLOSED_POSITION;

        while (opModeIsActive()) {
            if (gamepad1.dpadRightWasPressed()) position += BIG_STEP;
            if (gamepad1.dpadLeftWasPressed()) position -= BIG_STEP;
            if (gamepad1.dpadUpWasPressed()) position += SMALL_STEP;
            if (gamepad1.dpadDownWasPressed()) position -= SMALL_STEP;

            // קוראים את כל הכפתורים בכל סיבוב, כדי שלחיצה כשהסרבו כבוי לא תישמר לאחר כך
            boolean saveClosed = gamepad1.xWasPressed();
            boolean saveOpen = gamepad1.yWasPressed();
            boolean goToClosed = gamepad1.leftBumperWasPressed();
            boolean goToOpen = gamepad1.rightBumperWasPressed();
            if (running && goToClosed) position = BallStopperConstants.STOPPER_CLOSED_POSITION;
            if (running && goToOpen) position = BallStopperConstants.STOPPER_OPEN_POSITION;
            position = Range.clip(position, 0, 1);

            if (gamepad1.aWasPressed() && !running) {
                running = true;
                servo.setPosition(position); // קודם המיקום ורק אז הכוח, כדי שלא יקפוץ למיקום ישן
                servo.setPwmEnable();
            }
            if (gamepad1.bWasPressed()) {
                running = false;
                servo.setPwmDisable();
            }
            if (running) {
                servo.setPosition(position);
                if (saveClosed) BallStopperConstants.STOPPER_CLOSED_POSITION = position;
                if (saveOpen) BallStopperConstants.STOPPER_OPEN_POSITION = position;
            }

            telemetry.addData("מצב", running ? "הסרבו פועל (B = שחרור)" : "הסרבו כבוי (A = הפעלה, יקפוץ למיקום!)");
            telemetry.addData("מיקום", "%.3f", position);
            telemetry.addLine("להעתיק ל-BallStopperConstants (X = סגור, Y = פתוח):");
            // Locale.US = נקודה עשרונית ולא פסיק, כדי שיהיה אפשר להעתיק לקוד
            telemetry.addLine(String.format(Locale.US, "STOPPER_CLOSED_POSITION = %.3f;",
                    BallStopperConstants.STOPPER_CLOSED_POSITION));
            telemetry.addLine(String.format(Locale.US, "STOPPER_OPEN_POSITION = %.3f;",
                    BallStopperConstants.STOPPER_OPEN_POSITION));
            telemetry.update();
        }
        servo.setPwmDisable();
    }
}
