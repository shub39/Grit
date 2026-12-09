# Store screenshots

Renders the Play Store screenshots in
`fastlane/metadata/android/en-US/images/phoneScreenshots/` straight from the real Compose UI,
headlessly on the JVM. No emulator, no device, no manual retouching.

```bash
./gradlew :tools:screenshots:run
```

The command rewrites `1.png` … `5.png` and `7.png` … `11.png` in place. **The PNGs are generated —
never edit them by hand.** Change the frame (`frames.json`), the demo data (`sample_*.json`) or the
chrome (`MarketingFrame.kt`) and re-render instead.

> [!NOTE]
> `6.png` ("Homescreen Widgets") is **not** generated. That frame is a Glance/RemoteViews composite
> over a device wallpaper, and Glance needs an `AppWidgetHost` and an Android runtime, so it cannot
> be rendered on the JVM. It stays a hand-maintained asset — keep it out of `frames.json` so the
> renderer never touches it. `icon.png` and `featureGraphic.png` are hand-made as well.

## How it works

Each screenshot is a marketing frame: a palette-tinted background, a bold headline and a rounded
panel holding a real app screen. The screens are the production composables (`TasksPage`,
`HabitsList`, `AnalyticsPage`, `OverallAnalytics`, `Calendar`) driven by fixtures — no Koin graph, no
view models. The lambdas (`onAction`, `onNavigateBack`, …) are no-ops, and every piece of state the
screens read comes from `SampleData`.

Rendering uses `androidx.compose.ui.ImageComposeScene` from Compose Desktop. Phone frames are
1620x2880, wide frames are 3840x2160, matching the images that were on the listing before.

Two details make the output look like the app:

- **App density.** The app inside the panel is laid out at a higher density than the frame chrome
  (`FrameMetrics.appDensity`), so the panel shows a phone-sized window scaled up rather than a
  540dp tablet. This is what the previous hand-made images did, and it is why the headline and the
  app text have the same weight as on the store.
- **Wide frames get the real shell.** `FrameShell` reproduces
  `ResponsiveNavigationSceneDecorator`: `Row { NavRail(); Box(weight = 1f) { scene } }`, and the
  split screens use the same 40/60 (`ListDetailScene`) and 50/50 (`TwoPaneScene`) weights.

## `frames.json`

Every frame is data. `src/jvmMain/resources/frames.json` is ordered: first entry becomes `1.png`.

| Field              | Required | Meaning                                                                                                                        |
|:-------------------|:---------|:-------------------------------------------------------------------------------------------------------------------------------|
| `file`             | yes      | Output file name inside the output directory.                                                                                  |
| `headline`         | yes      | Bold copy in the top-left corner.                                                                                              |
| `screen`           | yes      | `TASKS`, `HABITS`, `HABIT_ANALYTICS`, `OVERALL_ANALYTICS`, `HABITS_ANALYTICS_SPLIT`, `HABITS_OVERALL_SPLIT`, `ANALYTICS_CALENDAR_SPLIT`. |
| `layout`           | yes      | `PHONE` (portrait, 1620x2880) or `WIDE` (landscape, 3840x2160).                                                                |
| `habit`            | no       | Key of a demo habit in `sample_habits.json`, for the analytics and calendar screens.                                           |
| `habitCategory`    | no       | Category the overall analytics page is filtered by, e.g. `Fitness`.                                                            |
| `gridScrollItem`   | no       | First visible card of the analytics grid, `0` shows the top of the page.                                                       |
| `gridScrollOffset` | no       | Pixel offset of `gridScrollItem`.                                                                                              |
| `weeklyPeriod`     | no       | `MONTHS_2`, `MONTHS_4`, `MONTHS_8` or `YEARS_1`, the period the weekly chart starts on.                                        |
| `calendarType`     | no       | `MONTH` or `YEAR`.                                                                                                             |
| `background`       | yes      | Frame background, `#rrggbb`.                                                                                                   |
| `seedColor`        | yes      | Material seed colour of the app inside the panel, `#rrggbb`.                                                                   |
| `headlineColor`    | yes      | Colour of the headline, `#rrggbb`.                                                                                             |

Adding a frame is: append an entry, re-render, commit the PNG. Adding a *new* screen is: add a
`ScreenKind` value and a branch in `FrameScreen`, then reference it from JSON.

## Flags

```bash
./gradlew :tools:screenshots:run --args="--only 4,10"        # subset, for iteration
./gradlew :tools:screenshots:run --args="--out /tmp/frames"  # different output directory
./gradlew :tools:screenshots:run --args="--config my.json"   # alternative frame list
```

Rendering every frame in one JVM is the slowest path and can be memory hungry on a small machine;
if the JVM gets killed, render two frames at a time with `--only`.

## `sample_habits.json`

Habit history is stored as a *rate* plus a seed instead of a list of dates, so a fixture stays a
few lines long while still producing a natural looking heat map. `SampleData` expands it into
`HabitStatus` rows and then runs the app's own functions from
`com.shub39.grit.logic.habits.repository` (`calculateConsistency`, `countCurrentStreak`,
`prepareLineChartData`, `calculateMeasurableTargets`, …) to build `HabitWithAnalytics` and
`OverallAnalytics`. A frame can therefore never show numbers the app could not produce.

| Field            | Required | Meaning                                                                       |
|:-----------------|:---------|:------------------------------------------------------------------------------|
| `key`            | yes      | Identifier referenced by `frames.json`.                                       |
| `title`          | yes      | Habit title.                                                                  |
| `description`    | no       | Subtitle under the title in the analytics header.                             |
| `time`           | yes      | Scheduled time, `HH:mm`.                                                      |
| `category`       | yes      | Category name from the same file.                                             |
| `days`           | no       | Scheduled weekdays, omitted means every day.                                  |
| `targetValue`    | no       | Measurable target, `> 0` makes the habit measurable.                          |
| `targetUnit`     | no       | Unit of `targetValue`, e.g. `pages`.                                          |
| `startedDaysAgo` | yes      | Drives "Started on" and the length of the history.                            |
| `historyDays`    | yes      | Days of history to generate, usually the same as `startedDaysAgo`.            |
| `rate`           | yes      | Share of days completed, `0.72` is a habit kept 72% of the time.              |
| `seed`           | yes      | Makes the generated history deterministic.                                    |
| `currentStreak`  | no       | Recent days forced to be completed, `0` also forces today to be *not* done.   |

## `sample_tasks.json`

| Field            | Required | Meaning                                                             |
|:-----------------|:---------|:--------------------------------------------------------------------|
| `categories`     | yes      | List of `{ id, name, index, color }`.                               |
| `tasks`          | yes      | List of tasks, each with `category`, `title` and optional sub-tasks. |
| `reminderInDays` | no       | Reminder offset in days, kept relative so a frame never shows a past date. |
| `reminderAt`     | no       | Reminder time, `HH:mm`.                                             |
| `subTasks`       | no       | List of `{ title, status, reminderInDays, reminderAt }`.            |

## Not automated in CI

There is deliberately no workflow for this. Rendering needs the Compose Desktop toolchain and the
output is reviewed before it ships, so the task is run locally and the PNGs are committed by hand.
