package org.firstinspires.ftc.teamcode.subsystems.vision;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של המצלמה (Limelight). הלוגיקה נמצאת ב-Vision.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת VisionConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class VisionConstants {

    // ---------- חומרה ----------
    public static final String LIMELIGHT = "limelight";

    /** מספר ה-pipeline ב-Limelight שמוגדר לזיהוי AprilTags (36h11). */
    public static int LIMELIGHT_APRILTAG_PIPELINE = 0; // מהקוד של הקבוצה

    // התקנת המצלמה על הצריח, מהמודל התלת-ממדי (2026-12-31). עוד לא בשימוש: ישמש לתיקון מהמצלמה (שלב 4).
    /** זווית ההטיה של המצלמה כלפי מעלה, במעלות. */
    public static double CAMERA_PITCH_DEGREES = 35.0;
    /** גובה העדשה מהרצפה, במטרים. */
    public static double CAMERA_LENS_HEIGHT_METERS = 0.437;
    /** גובה ה-AprilTags של ה-CELL מהרצפה, במטרים. */
    public static double HIVE_TAG_HEIGHT_METERS = 1.2722;
    /** מיקום העדשה ביחס לציר הצריח, במטרים. קדימה = כיוון הירי, ולכן שלילי = מאחורי הציר. */
    public static final double CAMERA_FORWARD_METERS = -0.101;
    public static final double CAMERA_RIGHT_METERS = 0.0;
    /** לאן המצלמה מסתכלת ביחס לכיוון הירי, במעלות. 0 = לאותו כיוון. */
    public static final double CAMERA_YAW_DEGREES = 0.0;
    public static final double CAMERA_ROLL_DEGREES = 0.0;

    /** תמונה ישנה יותר מזה (באלפיות שנייה) לא משמשת לכיוון. */
    public static long LIMELIGHT_MAX_STALENESS_MS = 100;

    // מיקומי ה-CELLS על המגרש נמצאים ב-HiveAimConstants.
}
