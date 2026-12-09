# Quick Launch and UI Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps use checkbox syntax.

**Goal:** Add a Quick Settings tile and a home-screen widget that open the scanner, redo the UI flat with a light/dark switch.

**Architecture:** `MainActivity` stays the only screen. Color moves to `values/colors.xml` and `values-night/colors.xml`. A small `Prefs` object holds language and theme. Tile and widget both fire a `PendingIntent` to `MainActivity`.

**Tech Stack:** Kotlin, AppCompat, Material, CameraX, ML Kit (unchanged).

**Spec:** `docs/superpowers/specs/2026-12-09-quick-launch-and-ui-design.md`

## Global Constraints

- `minSdk = 23`, `targetSdk = 35`, no new libraries.
- No change to `PhoneNumberDetector.kt` logic.
- Keep all 7 languages. No emoji in UI text.
- Theme choice: first run follows system, then saved choice wins.
- No lock-screen scanning, no floating button.

## Review Focus

- Theme switch recreates the activity: camera must restart and the detected number must survive.
- Tile tapped while the app is already open: bring it to front, no second instance.
- Language changed in app: widget text and tile label follow it.
- Android 14+: tile launch uses `PendingIntent`. Below API 34 uses the `Intent` overload.
- Camera permission not yet granted when opened from tile or widget: normal permission prompt appears.

---

### Task 1: Prefs, colors, theme
**Files:** Create `Prefs.kt`, `res/values/colors.xml`, `res/values-night/colors.xml`. Modify `res/values/styles.xml`.
- [ ] `object Prefs`: `language(ctx): AppLanguage`, `setLanguage(ctx, AppLanguage)`, `themeMode(ctx): Int` (`MODE_NIGHT_FOLLOW_SYSTEM` when unset), `setDark(ctx, Boolean)`.
- [ ] Colors: `bg`, `surface`, `text`, `muted`, `outline`, `accent`, `on_accent`, light and night variants.
- [ ] Theme: status and nav bar color from `@color/bg`; light status bar icons in day theme.

### Task 2: MainActivity UI
**Files:** Modify `MainActivity.kt`; delete unused white icon drawables; add `ic_moon.xml`.
- [ ] Apply `AppCompatDelegate.setDefaultNightMode(Prefs.themeMode)` before `super.onCreate`.
- [ ] Top bar: title, theme `SwitchCompat`, language pill (code only, no flag).
- [ ] Rounded camera container with centered viewfinder frame; large number text; status line.
- [ ] Bottom: full-width Call button (disabled until a number exists), then Pause/Resume and Flash text buttons. Flat solid fills.
- [ ] Strings: add `pause`, `resume`, `flash_on`, `flash_off`, `call`, `theme_dark` for 7 languages; strip emoji from existing strings; language dialog without flags.
- [ ] Add `onNewIntent` handling (no-op, keeps singleTop); manifest `launchMode="singleTop"`.

### Task 3: Quick Settings tile
**Files:** Create `ScanTileService.kt`, `res/drawable/ic_tile_scan.xml`. Modify manifest.
- [ ] `ScanTileService : TileService`: `onStartListening` sets `STATE_INACTIVE` and localized label; `onClick` launches `MainActivity` via `startActivityAndCollapse(PendingIntent)` on API 34+, `Intent` overload below.
- [ ] Manifest service with `BIND_QUICK_SETTINGS_TILE` and `QS_TILE` action.

### Task 4: Home-screen widget
**Files:** Create `ScanWidgetProvider.kt`, `res/layout/widget_scan.xml`, `res/xml/scan_widget_info.xml`, `res/drawable/widget_bg.xml`. Modify manifest and `Prefs.setLanguage` to refresh widgets.
- [ ] Provider sets localized text and a `PendingIntent` (`FLAG_IMMUTABLE`) opening `MainActivity`.

### Task 5: Build and verify
- [ ] Run `gradlew assembleDebug`, expect `BUILD SUCCESSFUL`.
- [ ] Report what could not be run on a device.
