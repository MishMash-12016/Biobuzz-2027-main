package org.firstinspires.ftc.teamcode.subsystems.hood;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של ההוד (זווית הירי). הלוגיקה נמצאת ב-Hood.java.
 *
 * TODO: אחרי המדידה עם "Hood Test" יתווספו כאן מיקומי הסרבו בזווית הנמוכה ובזווית הגבוהה.
 */
@Config
public class HoodConstants {

    public static final String HOOD_SERVO = "Hood";

    /** זווית היציאה של הכדור מעל האופק, במעלות, בשני קצות ההוד (מהמודל התלת-ממדי, 2026-12-31). */
    public static final double MIN_DEGREES = 47.9;
    public static final double MAX_DEGREES = 72.4;
}
