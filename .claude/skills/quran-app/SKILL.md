---
name: quran-app
description: Structure, theme, data and coding rules of this Quran Android app (Kotlin, Jetpack Compose, Material 3, Hilt, Ktor, Room). Use before adding or changing any screen, component, theme value, API, repository, database table or dependency in this project.
---

# Quran app

## Simple first

- Build the smallest version that a professional app would ship. Add complexity only when a real need appears.
- Use what Material 3, Compose or a library already in the project offers before writing something custom.
- Do not add an interface for something that will only ever have one implementation. Repositories are the exception, because the domain layer must not know the data layer.
- For a new kind of problem, look at how a well-known open-source app solves it, then copy the idea, not its size.
- Do only what was asked. Leave other screens and layers alone, and mention what you noticed instead.
- Delete code, resources and libraries that your change leaves unused.

## Comments

- No comments on models, injection, components or functions whose name already says it.
- Write one only for what the code cannot show: a trap, a license, an odd value in outside data, a TODO.

## Structure

Clean Architecture in one module, package `com.example.quran`:

| Package | Holds |
|---|---|
| `core` | Activity, `MainViewModel`, app state, settings, theme (`core/ui/theme`), icons, network monitor |
| `common` | Shared components (`common/components`) and navigation |
| `domain` | Models and repository interfaces, without Android code |
| `data` | `remote` (Ktor APIs and DTOs), `local` (Room), `repository` (implementations) |
| `di` | Hilt modules |
| `features/<name>/presentation/<screen>` | Screen, ViewModel, State, Navigation |

- Data goes one way: API → Room → repository `Flow` → ViewModel `StateFlow` → screen.
- A screen is split in two: `XScreen` gets the ViewModel, `XContent` takes only state and callbacks so it can be previewed.
- ViewModels use repository interfaces, never a DAO or an `HttpClient`.
- Add a use case only when logic is shared or does not fit in a repository.
- Add a screen as a `Destination` with its own `xRoute` in `Navigation.kt`.

## Theme

- Read colors, text and shapes from `MaterialTheme`. The palette, type scale and shapes in `core/ui/theme` fill Material's own roles.
- Add a custom value only when Material has no role for it. Those that exist: `BlueCard` and `OnBlueCard`, `QuranTheme.typography`, `AyahTextSize`, `QuranSpacing`.
- Everything must work in light and dark. For cards, bars, backgrounds and titles follow the skill `glass-style`.
- Fonts: Thmanyah Serif Display for titles and Thmanyah Serif Text for the rest of the interface, the font `kfgqpc_surah_titles.ttf` for the surah titles of the Mushaf, the King Fahd font for ayahs in Hafs (`kfgqpc_hafs.ttf`), for Warsh Scheherazade New with the usual dots or the King Fahd font with Maghribi dots (never modify these files). In Hafs write the sukun as U+06E1: its font draws U+0652 as the circle of a silent letter.
- Never commit `res/font/thmanyah_*.otf`: the license forbids sharing the files and the repository is public. A fresh clone needs the four files to compile.
- Reuse `common/components` and `QuranIcons` before drawing something new.
- The design comes from `figma-plugin/code.js`; previews of it are in `logo/`.

## Language

- Arabic is the default and right to left. Put every text in both `values` and `values-en`.
- Show numbers with `localizedDigits`. Use `start` and `end`, never left and right.

## Settings

- `MainViewModel` owns every setting of the whole app and saves it with `SettingsPreferences` (SharedPreferences). Add a new one to `AppSettings`.
- Screens receive settings as parameters from their route. They do not read the preferences themselves.

## Data

- `@TextApi`: Hafs and Warsh text of the King Fahd Complex, fixed to one version. The names of the surahs come with the app (`assets/quran/surahs.txt`), so home needs no connection. The text is one file for each riwaya: call `ensureText` before reading ayahs, and it is downloaded into Room the first time only.
- `@AudioApi`: mp3quran.net for reciters, surah audio and ayah timings.
- Reciters come from `RecitationRepository`. A `Recitation` is one recording: `surahs` may be incomplete and its timings may be empty. Its timings count ayahs as our text of the same riwaya does.
- Audio has two players over `RecitationPlayer`. `SurahPlayer` is for learning on the surah screen: one surah, highlighted ayah by ayah, no notification, stops with the screen. `BackgroundPlayer` is for listening from the Mushaf: it goes on through the surahs in `PlaybackService` (Media3) with a notification, and starts the surah again when the reciter changes. Both prefer a downloaded file to the link.
- `PlayerBar` controls the `BackgroundPlayer` on the Mushaf and home screens, and opens `PlayerScreen`. Android draws the notification: its colors come from `recitation_artwork.png`, and its extra buttons from `PlaybackService`.
- Downloads go through `DownloadRepository`, which uses the download manager of Android.
- Mushaf pages come from `MushafRepository`: the saved text, cut into the printed lines by `assets/mushaf/hafs_lines.txt` and `warsh_lines.txt`. `index` gives the first page of each surah, juz and page. Each file fits one version of its text only, so check every ayah again if either changes.
- The Mushaf pages are drawn from `assets/mushaf/hafs_shapes.bin` and `warsh_shapes.bin` by `MushafShapes`: every word of the 604 pages as a shape, with letters stretched to fill the line, made from the Madina font of DigitalKhatt. Each file fits its `_lines.txt` word by word, so both change together. Larger text puts the same shapes of Warsh on new lines, and `AyahText` draws Warsh from them on all other screens. Larger Hafs text and Warsh with Maghribi dots use the fonts.
- Warsh numbers ayahs differently from Hafs (6214 and 6236). Store and query ayahs, bookmarks and reading places with their `Riwaya`.
- Search goes through `SearchableText` and `searchPattern` in `domain/search`: they match ordinary spelling with the Uthmani text. The rule finds 99.9% of the words of Hafs, so test a change on the whole text.
- Changing a table needs a new database version and a `Migration` in `Db.kt`: marks and the reading place cannot be downloaded again.
- The chosen riwaya is `AppSettings.riwaya`: ViewModels read it from `SettingsPreferences`, composables from `LocalRiwaya`.
- Draw Quran text with `AyahText`, or with `LocalQuranFont` and `forQuranFont(font)` when drawing it by hand: the fonts need other codes for some marks. Compare every mark with the King Fahd font before using a new one.
- Call every API through `ApiClient`, which returns a `DataResult`. Never create or inject an `HttpClient` elsewhere.
- A repository function that can fail returns a `DataResult`. Wrap other work that can fail in `resultOf`. ViewModels handle `Failure` and never catch exceptions.
- Show a failed screen with `ErrorState`, and elsewhere use `DataError.title` and `DataError.message`. Never show the text of an exception.
- Add a `DataError` only when the reader needs a different message for it.
- Never change the Quran text, and never store an incomplete one.

## Connectivity

- `NetworkMonitor.isOnline` is the only source. The app-wide offline message lives in `QuranAppContent`; do not repeat it in screens.
- Reading works offline. Use the monitor to inform or to retry, never to block a request: handle `DataError.Offline` instead.

## Before finishing

- Run `./gradlew :app:assembleDebug :app:testDebugUnitTest`.
- Add or update the preview of a changed component in `app/src/debug`, and a unit test for logic.
- Say what was not tested, such as anything not seen on a phone.
- Commit or push only when asked.
