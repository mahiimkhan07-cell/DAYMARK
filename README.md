# DAYMARK — Android starter project

A minimal Bangla personal routine and expense tracker.

## Included
- Daily routine list with completion checkboxes
- Add routine title, time and duration
- One-time scheduled reminder for each routine entry
- Daily expense entries and categories
- Daily budget setting with 70% and 90% warning messages
- Daily/monthly summary
- Data stored locally using SharedPreferences

## Build
1. Install Android Studio (Hedgehog or newer).
2. Open this folder as an existing project.
3. Let Android Studio sync Gradle and install Android SDK 35 if requested.
4. Run on an Android phone (or Build > Build APK(s)).
5. Allow notification permission when prompted.

## Notes / limitations in this starter
- This is a first functional starter, not a polished production release.
- Routine reminders repeat daily after the first scheduled reminder. Android may clear alarms after a device restart; reopening the app does not yet restore all reminders automatically.
- Exact alarms may be restricted by Android battery/permission settings; the app falls back to an inexact alarm.
- Expense and routine data are stored on the device only. There is no cloud sync or backup yet.
- The boot receiver is included as a placeholder; alarm restoration after restart is not implemented yet.
