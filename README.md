# MishMash #12016 – BIOBUZZ 2026–2027

Official robot code for FIRST Tech Challenge Team MishMash #12016 for the 2026–2027 BIOBUZZ season.

## Built with

| Component | Used for |
|---|---|
| [FTC SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController) 12.0 | Robot controller, Java |
| [Road Runner](https://rr.brott.dev/) 1.0 | Autonomous motion |
| [FTC Dashboard](https://acmerobotics.github.io/ftc-dashboard/) | Live tuning and telemetry |

## Getting started

1. Install the latest [Android Studio](https://developer.android.com/studio).
2. Select **File → New → Project from Version Control**, paste the URL below, and click **Clone**.

   ```
   https://github.com/MishMash-12016/Biobuzz-2027-main
   ```

3. Wait for the Gradle sync to finish.
4. Connect to the Control Hub over Wi-Fi or USB, and run the **TeamCode** configuration.

## Project structure

The team's code is in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode`:

| Path | Contents |
|---|---|
| `Robot.java` | Brings all subsystems together |
| `subsystems/` | One folder per mechanism: its logic and its constants |
| `opmodes/` | Autonomous, TeleOp and tuning programs |
| `util/` | Shared helpers |
| `roadrunner/` | Road Runner drive, localization and tuning files |

## License

See [LICENSE](LICENSE) for the FTC SDK license terms. Road Runner and FTC Dashboard are distributed under their own licenses.
