package org.firstinspires.ftc.teamcode.subsystems.hood;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

/**
 * ההוד: סרבו שקובע את זווית הירי.
 *
 * כרגע הוא עובד רק במיקום סרבו (0 עד 1). המרה ממעלות למיקום תתווסף אחרי המדידה עם "Hood Test".
 *
 * הסרבו לא מדווח איפה הוא באמת. getPosition() מחזיר רק את המיקום האחרון שביקשנו.
 */
public class Hood {

    /** שינוי קטן מזה לא נשלח לסרבו, כדי לא להעמיס על הלולאה ולא להרעיד את ההוד. */
    private static final double MIN_CHANGE = 0.001;

    private final ServoImplEx servo; // null = הסרבו לא מוגדר ב-config
    private boolean active = false; // האם הסרבו מקבל פקודה
    private double position = Double.NaN; // NaN = עוד לא ביקשנו שום מיקום

    /** לא מזיז את הסרבו. */
    public Hood(HardwareMap hardwareMap) {
        servo = hardwareMap.tryGet(ServoImplEx.class, HoodConstants.HOOD_SERVO);
    }

    /** מזיז את הסרבו למיקום בין 0 ל-1. הסרבו נוסע לשם במהירות מלאה! */
    public void setPosition(double newPosition) {
        double clipped = Range.clip(newPosition, 0, 1);
        if (servo == null || (active && Math.abs(clipped - position) < MIN_CHANGE)) {
            return; // אין סרבו, או שהוא כבר שם
        }
        position = clipped;
        servo.setPosition(position);
        if (!active) {
            servo.setPwmEnable();
            active = true;
        }
    }

    /** מפסיק לשלוח פקודה לסרבו. ברוב הסרבואים זה משחרר אותו. */
    public void release() {
        if (servo != null) {
            servo.setPwmDisable();
            active = false;
        }
    }

    /** true אחרי הפקודה הראשונה, ועד release(). */
    public boolean isActive() {
        return active;
    }

    /** false = הסרבו לא מוגדר ב-Robot Configuration, וכל הפקודות לא עושות כלום. */
    public boolean isConnected() {
        return servo != null;
    }

    /** המיקום האחרון שביקשנו, או NaN אם עוד לא ביקשנו. */
    public double getPosition() {
        return position;
    }
}
