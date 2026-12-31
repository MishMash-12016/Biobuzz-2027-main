package org.firstinspires.ftc.teamcode.subsystems.drivetrain;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של ההנעה ב-TeleOp. הלוגיקה נמצאת ב-Drivetrain.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת DrivetrainConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 *
 * שימו לב: שמות מנועי ההנעה, הכיוונים שלהם וכיול Road Runner לא נמצאים כאן, אלא ב-PARAMS
 * ובבנאי של MecanumDrive.java, וב-PinpointLocalizer.java. גם תוכניות הכיול (tuning) קוראות משם,
 * ולכן אסור שיהיה להם עותק שני כאן. את הקבצים האלה רק הצוות מעדכן, אחרי כיול.
 */
@Config
public class DrivetrainConstants {

    /**
     * הכיוון (במעלות, במערכת הצירים של Road Runner) ש"קדימה" של הנהג מצביע אליו בתחילת ה-TeleOp.
     * 90° – כמו בקוד הקודם של הקבוצה, לשתי הבריתות.
     * (המסלולים האוטונומיים כתובים באותה מערכת צירים לשתי הבריתות – ראו MainAuto.)
     */
    public static double DRIVER_FORWARD_DEGREES = 90;

    /** סטיק שזז פחות מזה נחשב "לא זז" (deadband) – מונע זחילה של הרובוט. */
    public static double STICK_DEADBAND = 0.1; // מהקוד של הקבוצה

    // ---------- איפוס מיקום בפינה של ה-GARDEN (כפתור SHARE) ----------
    // מהמודל התלת-ממדי של הרובוט (2026-12-31), בלי פגושים. TODO: אם יש פגושים, להוסיף את העובי שלהם.
    // "המרכז" הוא האמצע בין ארבעת הגלגלים. הוא לא באמצע האורך של הרובוט, כי האיסוף בולט קדימה.
    /** מהמרכז עד הקצה האחורי (הגלגלים האחוריים), באינצ'ים. */
    public static double CENTER_TO_REAR_INCHES = 196 / 25.4;
    /** מהמרכז עד הצד (הצד החיצוני של הגלגלים), באינצ'ים. */
    public static double CENTER_TO_SIDE_INCHES = 160.85 / 25.4;
    /** המרחק מאמצע המגרש לקיר, באינצ'ים (מגרש של 144, לפי המדריך). */
    public static double FIELD_HALF_INCHES = 72;
    /** הזווית בפינה: האיסוף פונה לצד של ה-LOADING ZONE של הברית השנייה. */
    public static double CORNER_HEADING_DEGREES = 90;
}
