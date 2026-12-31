package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.util.InterpolationTable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * טבלת הירי: לכל מרחק שמדדנו, מהירות השוטר ומיקום הסרבו של ההוד. בין המדידות מחשבים לבד (אינטרפולציה).
 *
 * המדידות וה-PIDF נשמרים בקובץ על ה-Control Hub, ולכן הם נשארים גם אחרי כיבוי והתקנת קוד חדש.
 * את הקובץ כותבת התוכנית "Shooter Table Tuner". ה-TeleOp והאוטונומי רק קוראים ממנו.
 *
 * אין מדידות בקובץ? המהירות מגיעה מ-SHOT_TABLE שב-ShooterConstants, וההוד לא זז.
 *
 * שימו לב: כש-PIDF שמור בקובץ, הוא מחליף את הערכים שכתובים ב-ShooterConstants.
 */
public class ShotTable {

    private static final String FILE_NAME = "mishmash-shots.txt";
    /** שתי מדידות קרובות מזה (באינצ'ים) נחשבות אותו מרחק: החדשה מחליפה את הישנה. */
    private static final double SAME_DISTANCE_INCHES = 1.0;

    /** מדידה אחת: מהמרחק הזה, עם המהירות וההוד האלה, הכדורים נכנסים. */
    public static class Shot {
        public final double distance; // אינצ'ים, מציר הצריח ל-CELL
        public final double velocity; // ticks לשנייה
        public final double hood;     // מיקום הסרבו, 0 עד 1

        public Shot(double distance, double velocity, double hood) {
            this.distance = distance;
            this.velocity = velocity;
            this.hood = hood;
        }
    }

    // static = משותף לכל התוכניות, ונקרא מהקובץ פעם אחת מאז שהרובוט נדלק.
    private static final List<Shot> shots = new ArrayList<>();
    private static boolean loaded = false;
    private static boolean pidfSaved = false;

    private InterpolationTable velocities;
    private InterpolationTable hoods; // null = אין מדידות

    public ShotTable() {
        if (!loaded) {
            fromText(ReadWriteFile.readFile(file())); // קובץ שלא קיים נקרא כטקסט ריק
            loaded = true;
        }
        rebuild();
    }

    // ---------- מידע ----------

    /** המהירות שמתאימה למרחק, ב-ticks לשנייה. */
    public double getVelocity(double distance) {
        return velocities.get(distance);
    }

    /** מיקום הסרבו של ההוד שמתאים למרחק, או NaN אם עוד אין מדידות. */
    public double getHoodPosition(double distance) {
        return hoods == null ? Double.NaN : hoods.get(distance);
    }

    /** המדידות, מהמרחק הקטן לגדול. */
    public List<Shot> getShots() {
        return Collections.unmodifiableList(shots);
    }

    /** האם ה-PIDF מגיע מהקובץ, ולא מ-ShooterConstants. */
    public boolean isPidfSaved() {
        return pidfSaved;
    }

    // ---------- שינויים. כל פעולה גם שומרת לקובץ, ומחזירה false אם השמירה נכשלה ----------

    /** מוסיף מדידה. אם כבר יש מדידה כמעט באותו מרחק, היא מוחלפת. */
    public boolean add(Shot shot) {
        shots.removeIf(old -> Math.abs(old.distance - shot.distance) < SAME_DISTANCE_INCHES);
        shots.add(shot);
        rebuild();
        return save();
    }

    /** מוחק את המדידה הכי קרובה למרחק הזה. */
    public boolean removeNearest(double distance) {
        if (shots.isEmpty()) {
            return true;
        }
        shots.remove(Collections.min(shots, (a, b) -> Double.compare(
                Math.abs(a.distance - distance), Math.abs(b.distance - distance))));
        rebuild();
        return save();
    }

    /** שומר את ה-PIDF שנמצא עכשיו ב-ShooterConstants. */
    public boolean savePidf() {
        pidfSaved = true;
        return save();
    }

    // ---------- פונקציות עזר ----------

    private void rebuild() {
        shots.sort((a, b) -> Double.compare(a.distance, b.distance));
        if (shots.isEmpty()) {
            velocities = new InterpolationTable(ShooterConstants.SHOT_TABLE);
            hoods = null;
            return;
        }
        double[][] velocityPoints = new double[shots.size()][];
        double[][] hoodPoints = new double[shots.size()][];
        for (int i = 0; i < shots.size(); i++) {
            Shot shot = shots.get(i);
            velocityPoints[i] = new double[]{shot.distance, shot.velocity};
            hoodPoints[i] = new double[]{shot.distance, shot.hood};
        }
        velocities = new InterpolationTable(velocityPoints);
        hoods = new InterpolationTable(hoodPoints);
    }

    private static File file() {
        return AppUtil.getInstance().getSettingsFile(FILE_NAME);
    }

    private static boolean save() {
        try {
            ReadWriteFile.writeFileOrThrow(file(), toText());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** הטקסט של הקובץ. כל שורה היא מדידה (shot) או ה-PIDF. */
    static String toText() {
        // Locale.US = נקודה עשרונית ולא פסיק, כדי שאפשר יהיה לקרוא את המספרים בחזרה
        StringBuilder text = new StringBuilder();
        if (pidfSaved) {
            text.append(String.format(Locale.US, "pidf %.6f %.6f %.6f %.7f %.4f\n",
                    ShooterConstants.SHOOTER_P, ShooterConstants.SHOOTER_I, ShooterConstants.SHOOTER_D,
                    ShooterConstants.SHOOTER_F, ShooterConstants.SHOOTER_S));
        }
        for (Shot shot : shots) {
            text.append(String.format(Locale.US, "shot %.1f %.0f %.3f\n", shot.distance, shot.velocity, shot.hood));
        }
        return text.toString();
    }

    /** קורא את הטקסט של הקובץ. שורה פגומה מדלגים עליה, כדי שהרובוט לא ייפול באמצע תחרות. */
    static void fromText(String text) {
        shots.clear();
        pidfSaved = false;
        for (String line : text.split("\n")) {
            String[] words = line.trim().split("\\s+");
            double[] numbers = new double[words.length - 1];
            try {
                for (int i = 0; i < numbers.length; i++) {
                    numbers[i] = Double.parseDouble(words[i + 1]);
                }
            } catch (NumberFormatException e) {
                continue;
            }
            if (words[0].equals("shot") && numbers.length == 3) {
                shots.add(new Shot(numbers[0], numbers[1], numbers[2]));
            } else if (words[0].equals("pidf") && numbers.length == 5) {
                ShooterConstants.SHOOTER_P = numbers[0];
                ShooterConstants.SHOOTER_I = numbers[1];
                ShooterConstants.SHOOTER_D = numbers[2];
                ShooterConstants.SHOOTER_F = numbers[3];
                ShooterConstants.SHOOTER_S = numbers[4];
                pidfSaved = true;
            }
        }
    }
}
