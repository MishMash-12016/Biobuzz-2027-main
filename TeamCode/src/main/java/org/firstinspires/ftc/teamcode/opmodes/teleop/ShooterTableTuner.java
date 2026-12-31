package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.drivetrain.DrivetrainConstants;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShotTable;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.HiveAim;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

/**
 * תוכנית כוונון (לא למשחק): מוצאים לכל מרחק את מהירות השוטר ואת מיקום ההוד, ומכווננים את ה-PIDF.
 * הכול בשלט אחד (gamepad1). מה ששומרים נכתב לקובץ, וה-TeleOp והאוטונומי משתמשים בו לבד (ראו ShotTable).
 *
 * איך מודדים:
 *   1. ב-INIT בוחרים ברית: X (ריבוע) = כחול, B (עיגול) = אדום. לוחצים ▶.
 *   2. מצמידים את הרובוט לפינה של ה-GARDEN שלנו (כמו ב-TeleOp) ולוחצים share.
 *   3. קודם מכווננים PIDF: RT מפעיל את השוטר, משנים עד שהמהירות בפועל קרובה ליעד ויציבה, ושומרים עם A.
 *   4. נוסעים לנקודת ירי. הצריח מתכוון לבד, והמרחק (מציר הצריח) מופיע במסך.
 *   5. משנים מהירות והוד, ויורים: מחזיקים LB (מעצור פתוח) ואז RB. כשהכדורים נכנסים כמה פעמים ברצף, A שומר.
 *   6. חוזרים על 4-5 מכמה מרחקים.
 *   7. X עובר למצב "בדיקת טבלה": המהירות וההוד מחושבים לבד. נוסעים למרחק שלא מדדנו ובודקים שהכדורים נכנסים.
 *
 * זהירות: ההוד לא זז עד הלחיצה הראשונה על חץ למעלה/למטה כשהערך "הוד" נבחר (או עד מצב "בדיקת טבלה").
 * אז הוא קופץ במהירות מלאה למיקום שעל המסך. בפעם הראשונה למדוד קודם את הקצוות עם "Hood Test".
 *
 * הכפתורים:
 *   סטיק שמאלי / ימני – נסיעה / סיבוב
 *   options / share   – איפוס כיוון / איפוס כללי בפינה
 *   RB / LB           – החזקה: איסוף והובלה פנימה / פתיחת המעצור
 *   RT / LT           – הפעלת השוטר / עצירה
 *   חץ ימינה / שמאלה  – איזה ערך משנים: מהירות, הוד, P, I, D, F, S
 *   חץ למעלה / למטה   – שינוי הערך
 *   Y (משולש)         – צעד גדול / צעד קטן
 *   A (איקס)          – שמירה: כשנבחרו מהירות או הוד – מדידה. כשנבחר P, I, D, F או S – ה-PIDF
 *   B (עיגול)         – מחיקת המדידה הקרובה ביותר למרחק הנוכחי
 *   X (ריבוע)         – מעבר בין כוונון ידני לבדיקת הטבלה
 */
@TeleOp(name = "Shooter Table Tuner", group = "Tuning")
public class ShooterTableTuner extends LinearOpMode {

    /** הערכים שאפשר לשנות. לכל אחד: שם, צעד גדול, צעד קטן, הערך הגדול ביותר, ואיך להציג אותו. */
    private enum Value {
        VELOCITY("מהירות", 50, 10, 3000, "%.0f"),
        HOOD("הוד", 0.02, 0.005, 1, "%.3f"),
        P("P", 0.005, 0.0005, 1, "%.4f"),
        I("I", 0.001, 0.0001, 1, "%.4f"),
        D("D", 0.0005, 0.00005, 0.1, "%.5f"),
        F("F", 0.00002, 0.000002, 0.002, "%.6f"),
        S("S", 0.01, 0.002, 0.5, "%.3f");

        final String title;
        final double bigStep;
        final double smallStep;
        final double max;
        final String format;

        Value(String title, double bigStep, double smallStep, double max, String format) {
            this.title = title;
            this.bigStep = bigStep;
            this.smallStep = smallStep;
            this.max = max;
            this.format = format;
        }
    }

    private Robot robot;
    private final HiveAim hiveAim = new HiveAim();
    private boolean poseKnown = false; // רק אחרי share. בלי מיקום אין מרחק.

    private Value selected = Value.VELOCITY;
    private boolean bigSteps = true;
    private boolean testingTable = false; // true = המהירות וההוד מהטבלה, false = ידני
    private double velocity = ShooterConstants.SHOOTER_TARGET_VELOCITY;
    private double hood = 0.5;
    private String message = "";

    @Override
    public void runOpMode() {
        robot = new Robot(hardwareMap, PoseStorage.currentPose);

        while (opModeInInit()) {
            if (gamepad1.xWasPressed()) PoseStorage.alliance = Alliance.BLUE;
            if (gamepad1.bWasPressed()) PoseStorage.alliance = Alliance.RED;
            telemetry.addData("ברית (X=כחול, B=אדום)", PoseStorage.alliance);
            showShots();
            telemetry.update();
        }
        if (isStopRequested()) return;

        // "בולעים" לחיצות שנשארו מה-INIT, כדי שלא ימחקו מדידה או ישנו מצב
        gamepad1.xWasPressed();
        gamepad1.bWasPressed();
        gamepad1.aWasPressed();
        robot.start();

        while (opModeIsActive()) {
            robot.update();
            drive();
            chooseMode();
            if (testingTable) {
                testTable();
            } else {
                changeValue();
                saveOrDelete();
            }
            shoot();
            showTelemetry();
        }
        robot.stopAll();
    }

    private void drive() {
        if (gamepad1.optionsWasPressed()) {
            robot.drive.resetDriverForward();
        }
        if (gamepad1.shareWasPressed()) {
            robot.drive.resetPoseInGardenCorner();
            poseKnown = true;
        }

        double forward = applyDeadband(-gamepad1.left_stick_y);
        double left = applyDeadband(-gamepad1.left_stick_x);
        double turn = applyDeadband(-gamepad1.right_stick_x);

        if (poseKnown) {
            hiveAim.aim(robot.turret, PoseStorage.alliance, robot.drive.getPose(), robot.drive.getHeadingVelocity());
        }
        robot.drive.driveFieldCentric(forward, left, turn);
    }

    private void chooseMode() {
        if (!gamepad1.xWasPressed()) {
            return;
        }
        if (!testingTable && (!poseKnown || robot.shotTable.getShots().isEmpty())) {
            warn("אין מה לבדוק: צריך share ולפחות מדידה אחת");
            return;
        }
        testingTable = !testingTable;
        message = "";
        if (!testingTable) {
            // חוזרים לידני מהמקום שבו הטבלה עמדה, כדי שההוד והמהירות לא יקפצו
            velocity = robot.shotTable.getVelocity(distance());
            hood = robot.shotTable.getHoodPosition(distance());
        }
        // לחיצות שנשארו מהמצב הקודם לא יופעלו עכשיו
        gamepad1.aWasPressed();
        gamepad1.bWasPressed();
        gamepad1.dpadUpWasPressed();
        gamepad1.dpadDownWasPressed();
    }

    /** מצב בדיקה: המהירות וההוד מחושבים מהטבלה לפי המרחק, בדיוק כמו במשחק. */
    private void testTable() {
        velocity = robot.shotTable.getVelocity(distance());
        hood = robot.shotTable.getHoodPosition(distance());
        robot.hood.setPosition(hood);
        robot.shooter.adjustVelocity(velocity); // משפיע רק אם השוטר כבר מסתובב
    }

    private void changeValue() {
        int step = 0;
        if (gamepad1.dpadRightWasPressed()) step++;
        if (gamepad1.dpadLeftWasPressed()) step--;
        int count = Value.values().length;
        selected = Value.values()[(selected.ordinal() + step + count) % count]; // אחרי האחרון חוזרים לראשון

        if (gamepad1.yWasPressed()) bigSteps = !bigSteps;

        int direction = 0;
        if (gamepad1.dpadUpWasPressed()) direction++;
        if (gamepad1.dpadDownWasPressed()) direction--;
        if (direction != 0) {
            if (selected == Value.HOOD && !robot.hood.isActive()) {
                robot.hood.setPosition(hood); // הלחיצה הראשונה רק מפעילה את ההוד במיקום שעל המסך
            } else {
                double change = direction * (bigSteps ? selected.bigStep : selected.smallStep);
                set(selected, Range.clip(get(selected) + change, 0, selected.max));
            }
        }
        robot.shooter.adjustVelocity(velocity); // משפיע רק אם השוטר כבר מסתובב
        if (robot.hood.isActive()) {
            robot.hood.setPosition(hood);
        }
    }

    private double get(Value value) {
        switch (value) {
            case VELOCITY: return velocity;
            case HOOD: return hood;
            case P: return ShooterConstants.SHOOTER_P;
            case I: return ShooterConstants.SHOOTER_I;
            case D: return ShooterConstants.SHOOTER_D;
            case F: return ShooterConstants.SHOOTER_F;
            default: return ShooterConstants.SHOOTER_S;
        }
    }

    private void set(Value value, double number) {
        switch (value) {
            case VELOCITY: velocity = number; break;
            case HOOD: hood = number; break;
            case P: ShooterConstants.SHOOTER_P = number; break;
            case I: ShooterConstants.SHOOTER_I = number; break;
            case D: ShooterConstants.SHOOTER_D = number; break;
            case F: ShooterConstants.SHOOTER_F = number; break;
            default: ShooterConstants.SHOOTER_S = number; break;
        }
    }

    private void saveOrDelete() {
        if (gamepad1.aWasPressed()) {
            if (selected != Value.VELOCITY && selected != Value.HOOD) {
                report(robot.shotTable.savePidf(), "ה-PIDF נשמר");
            } else if (!poseKnown) {
                warn("לא נשמר: אין מרחק. לאפס בפינה (share)");
            } else if (!robot.hood.isActive()) {
                warn("לא נשמר: ההוד עוד לא הופעל");
            } else {
                report(robot.shotTable.add(new ShotTable.Shot(distance(), velocity, hood)), "המדידה נשמרה");
            }
        }
        if (gamepad1.bWasPressed()) {
            if (!poseKnown || robot.shotTable.getShots().isEmpty()) {
                warn("אין מה למחוק");
            } else {
                report(robot.shotTable.removeNearest(distance()), "המדידה הקרובה נמחקה");
            }
        }
    }

    private void report(boolean saved, String success) {
        if (saved) {
            message = success;
        } else {
            warn("השמירה לקובץ נכשלה! לצלם את המסך");
        }
    }

    private void warn(String text) {
        message = text;
        gamepad1.rumble(200);
    }

    private void shoot() {
        if (gamepad1.right_bumper) {
            robot.collect();
        } else {
            robot.stopCollecting();
        }
        if (gamepad1.left_bumper) {
            robot.stopper.open();
        } else {
            robot.stopper.close();
        }
        if (gamepad1.right_trigger > 0.5) {
            robot.shooter.spinUp(velocity);
        } else if (gamepad1.left_trigger > 0.5) {
            robot.shooter.stop();
        }
    }

    private double distance() {
        return poseKnown ? HiveAim.distanceToNearestCell(robot.drive.getPose()) : Double.NaN;
    }

    private double applyDeadband(double value) {
        return Math.abs(value) > DrivetrainConstants.STICK_DEADBAND ? value : 0.0;
    }

    private void showTelemetry() {
        telemetry.addData("מצב (X)", testingTable ? "בדיקת טבלה – הכול לבד" : "כוונון ידני");
        if (!message.isEmpty()) {
            telemetry.addLine(message);
        }
        if (poseKnown) {
            telemetry.addData("מרחק", "%.1f אינץ'", distance());
        } else {
            telemetry.addData("מרחק", "לא ידוע – לאפס בפינה (share)");
        }
        telemetry.addData("צריח מכוון", poseKnown && robot.turret.isOnTarget());
        telemetry.addData("שוטר בפועל / יעד", "%.0f / %.0f",
                robot.shooter.getCurrentVelocity(), robot.shooter.getTargetVelocity());
        telemetry.addData("שוטר מוכן", robot.shooter.isReady());

        for (Value value : Value.values()) {
            String arrow = value == selected && !testingTable ? "► " : "";
            telemetry.addData(arrow + value.title, value.format, get(value));
        }
        telemetry.addData("צעד (Y)", bigSteps ? "גדול" : "קטן");
        if (!robot.hood.isConnected()) {
            telemetry.addLine("אין סרבו Hood ב-Robot Configuration!");
        } else if (!robot.hood.isActive()) {
            telemetry.addLine("ההוד כבוי. לבחור \"הוד\" וללחוץ חץ למעלה: יקפוץ למיקום שעל המסך!");
        }
        showShots();
        telemetry.update();

        // גרף ב-FTC Dashboard: כך רואים אם המהירות מתנדנדת או לא מגיעה ליעד
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("shooter target", robot.shooter.getTargetVelocity());
        packet.put("shooter velocity", robot.shooter.getCurrentVelocity());
        FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }

    private void showShots() {
        telemetry.addData("PIDF", robot.shotTable.isPidfSaved() ? "שמור בקובץ" : "מהקוד");
        telemetry.addData("מדידות שמורות", robot.shotTable.getShots().size());
        for (ShotTable.Shot shot : robot.shotTable.getShots()) {
            telemetry.addLine(String.format("%.1f אינץ': מהירות %.0f, הוד %.3f", shot.distance, shot.velocity, shot.hood));
        }
    }
}
