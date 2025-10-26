ShiftLoggerApp - Single-button attendance logger (Java)

What it does:
- Simple Android app with one button "تسجيل بصمة" to record Entry/Exit timestamps.
- Detects shift (Morning/Evening) per rules and saves records to a CSV file in Downloads:
  downloads/attendance_log.csv
- CSV columns: Date,Type,Time,Shift,Notes
- CSV can be opened in Excel.

How to build:
1. Open Android Studio -> Open existing project -> point to this folder.
2. Let Gradle sync and press Run (select your device).
3. Grant storage permissions if prompted.

Notes:
- For Android 11+ the app requests All Files Access to write to Downloads.
- The app uses a simple heuristic to mark Entry/Exit: first punch of day -> Entry, second -> Exit.

