# MyPlanner

A simple, offline-first daily planner for Android. Keep a recurring daily schedule, one-off reminders and notes in one place, and track your streak.

Built with Kotlin, Jetpack Compose (Material 3) and Room. No account and no network access. Everything is stored on the device.

## Screenshots

| Today | Calendar | Notebook |
|:--:|:--:|:--:|
| ![Today](docs/screenshots/today.png) | ![Calendar](docs/screenshots/calendar.png) | ![Notebook](docs/screenshots/notebook.png) |

| Reminders | Note editor | Add to schedule |
|:--:|:--:|:--:|
| ![Reminders](docs/screenshots/today-reminders.png) | ![Editor](docs/screenshots/editor.png) | ![Schedule dialog](docs/screenshots/schedule-dialog.png) |

| Settings |
|:--:|
| ![Settings](docs/screenshots/settings.png) |

_Screenshots use sample data: 8 notebooks, 32 notes, 20 reminders and 12 schedule items._

## Features

### Today
- Personal greeting using the name you set in Settings.
- Progress card showing how much of today's plan is done.
- Summary tiles for reminders, notes and your current **streak**.
- Today's recurring schedule items and reminders, which you can tick off.

### Schedule and reminders
- **Schedule items**: title, optional note, time, and the weekdays they repeat on. Completion is tracked per day.
- **Reminders**: one-off items with a date and an optional time.
- Add, edit and delete from the app's dialogs, with a Material time picker.

### Calendar
- Month view for browsing days.
- Pick a day to see its schedule items and reminders.
- "Today" button to jump back to the current date.

### Notebook
- Create, rename and delete notebooks. Deleting a notebook keeps its notes.
- Filter notes by notebook and search across them.
- Full-screen note editor with a title, a body and a notebook picker.

### Settings
- Colour themes: purple, green, indigo, or dynamic (Material You).
- Appearance mode: system, light or dark.
- Edit your display name.
- Delete all data.

## Tech stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (bottom tabs) |
| Persistence | Room 2.8 (SQLite) with KSP |
| Architecture | MVVM: `ViewModel` + repositories + DAOs, state exposed as `StateFlow` |
| Min / target SDK | 26 / 36 |

## Project structure

```
app/src/main/java/com/myplanner/app/
├── data/          Room database, DAOs, models and repositories
├── ui/
│   ├── components/  Shared widgets and dialogs
│   ├── navigation/  NavHost and bottom tabs
│   ├── screens/     today, calendar, notebook, editor, settings
│   └── theme/       Colours and Material theme
└── util/          Date helpers and streak calculation
```

## Getting started

1. Clone the repo:
   ```sh
   git clone https://github.com/<your-username>/MyPlanner.git
   ```
2. Open it in a recent version of Android Studio.
3. Let Gradle sync, then run the `app` configuration on an emulator or device (Android 8.0 / API 26 or higher).

Or build from the command line:

```sh
./gradlew assembleDebug
```

## Updating the screenshots

Run the app, then capture each screen into `docs/screenshots/` using the file names used above:

```sh
adb exec-out screencap -p > docs/screenshots/today.png
```

## License

Add a license of your choice (for example MIT) before publishing.
