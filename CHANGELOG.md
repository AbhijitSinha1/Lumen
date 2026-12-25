# Changelog

## 2.4.0 — 2026-12-25

**App changes required:** Optional (existing apps automatically receive upgraded spring physics and liquid navigation pills; new Living Motion components are opt-in)

### Added
- Motion expression tiers (`LumenMotionTier`: `Expressive`, `Focused`, `Reduced`) via `LumenTheme(motionTier = …)` on Android and `data-motion` on web, with OS reduced-motion unconditionally forcing `Reduced`.
- Single-source spring presets (`snappy`, `spatial`, `expressive` with CSS `linear()` curves), cycle durations (`ambientBreathMs`, `celebrationBurstMs`), and ambient glow tokens (`ambient_glow_primary`, `ambient_glow_accent`) in `tokens/lumen.tokens.json`, generated across Kotlin (`LumenMotionTokens.kt`, `Color.kt`), Android XML, CSS, Tailwind v4, and flat JSON.
- Android Living Motion components: `Modifier.lumenAmbientGlow`, `LumenSharedContainer` / `LumenSharedContent` / `Modifier.lumenSharedBounds`, `LumenFluidChart` (24-vertex curve morphing, magnetic haptic scrub, optional 3.2 s `livePulse`), `LumenCelebration` (900 ms geometric sunrise milestone burst), multi-stage `LumenButton(state = Idle | Loading | Done)`, and Pull-to-Raise-Sun in `LumenPullToRefresh`.
- Web Living Motion runtime: `lumen-web/lumen-motion.js` (zero-dependency, < 4 KB minified: `bindSpecularCards`, `bindLiquidNav`, `flipList`, `bindMagneticChart`), plus CSS `.lumen-live-dot`, `.lumen-ambient-surface`, `.lumen-shared-card` View Transitions hooks, and hard reduced-motion overrides.
- Interactive Living Motion Lab in both `:catalog` and `lumen-web/demo.html`, plus JVM unit tests (`FluidChartMathTest`) and 9-point CI verification gate.

### Changed
- Upgraded `LumenBottomNav` and `LumenSegmented` to asymmetric elastic liquid navigation pills (500f leading / 380f trailing stiffness in Expressive).
- Upgraded `LumenListRow` and `LumenQuestionCard` swipe gestures with proportional icon scaling/rotation and clipped radial colour blooms at the commit threshold (strictly reversible with Undo).
- Upgraded `lumenPressScale`, `lumenSwipeBetween`, `LumenSharedAxisX`, and `LumenFadeThrough` to interruptible 2.4 physics springs.
- Updated README Brand rules for interruptible springs, live-connection pulses, subtle Expressive hero light, and motion tiers.

## 2.3.0 — 2026-12-25

**App changes required:** None (drop-in upgrade from 2.2.0; retires PIT patches for `Numbers.kt`, `Insights.kt`, `Loading.kt`)

### Fixed
- Compilation errors in `Numbers.kt` (`rollSpec` constructing `ContentTransform` directly), `Insights.kt` (`LumenSparkline`), and `Loading.kt` (`LumenSunrise` hoisting `LumenTheme.reducedMotion` outside `remember`).
- Sanitized sample data in `catalog/` and KDoc in `Lists.kt` to clearly invented placeholder names.
- Dark `Neutral` tile contrast: added `neutral_soft` / `on_neutral_soft` tokens (>= 4.5:1 WCAG AA) instead of `surfaceSunken`.
- Added missing `focus_ring` token (aliased to `primary`) so `--lumen-focus-ring` in `lumen-components.css` resolves cleanly.

### Added
- `LumenTextField`: `keyboardActions`, `onDone`, `leadingIcon`, `placeholder`, and nullable `label`.
- `LumenAmount`: optional `label` override for `Reversed` / `Transfer` with synced TalkBack spoken descriptions.
- `LumenQuestionCard`: `resetKey` so callers can restore cards after failed async saves, and optional nullable `onSkip` (hides Skip button and swipe-to-skip when null).
- `LumenListRow`: `containerColor` (for bottom sheets / transparent surfaces) and `supportingMaxLines`.
- Automated verification script (`tools/verify.py`), release packager (`tools/package-release.sh`), and GitHub Actions CI gate.

### Changed
- Migrated Gradle modules from deprecated `kotlinOptions` to `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }`.
- Unified `LumenStatusChip` neutral styling across Android and web (`surfaceSunken` fill with 1 dp / 1 px `line` border).

## 2.2.0 — 2026-12-24

From the CDE (web app) review: Lumen as one brand across Android and the web, still app-neutral.

### Added
- `tokens/lumen.tokens.json` as the single source of truth and `tools/generate.py`, which generates Android colour XML, `Color.kt`, and the web outputs.
- `lumen-web/`: `lumen.css` (CSS variables for light, dark, `prefers-color-scheme`, type scale, space, radius, sizes, motion with reduced-motion, density), `lumen-tailwind.css` (Tailwind v4 `@theme inline`), `lumen-components.css` (status chip, change and gain/loss, cards, rows, nav, focus), `lumen.tokens.flat.json` (resolved colours for chart libraries), WOFF fonts with licences.
- `gain` / `loss` (+ `_soft`) tokens for the user's own value, defaulting to success / danger; `LumenChange(meaning = GainLoss)` with ▲ ▼.
- `success_strong` / `on_success_strong` (strong success fill in both themes).
- `LumenStatusChip` and `LumenStatusLevel` (neutral, ok, check, action).
- `LumenDensity` (Comfortable, Compact) via `LumenTheme(density = …)`; `LumenListRow` follows it. Web: `data-density="compact"`, applied only with a fine pointer.
- `chart_grid` token and `lumenChartColors` (series, grid, axis text, benchmark, gain/loss markers).
- `LumenPermanentNavDrawer` (240 dp) and shared navigation widths and breakpoints in `LumenSpace`.

### Changed
- README: rule that figures never use monospace faces; rules for change meaning, states vs categories, density, navigation by width, and charts.

## 2.1.0 — 2026-12-24

From the PIT developer's round-two feedback, kept app-neutral.

### Breaking
- `LumenTone` set is now Jade, Indigo, Plum, Sky, Olive, Slate (+ Neutral). Saffron and Terracotta tones were removed so categorical colour never collides with "attention" (saffron) or danger (red). Colour tokens `cat_saffron*` / `cat_terracotta*` → `cat_sky*` / `cat_olive*`.
- `LumenTone.forKey` is now documented for legend-backed sets only; assign tones by meaning and use Neutral for unlabelled items.

### Added
- `change_up` / `change_down` colour tokens and `LumenChange` (arrow + sign + colour) for any rising/falling value.
- `LumenSparkline` (trend line, optional dot per data point) and `LumenBarRow` (ranked breakdown bar).
- `LumenQuestionCard`: one-tap answers, pre-highlighted suggestion, swipe right to accept / left to skip, context and consequence lines.
- `LumenStatusLine` (always-visible freshness, stale state) and `LumenErrorBanner` (specific problem + one action).
- Multi-select on `LumenListRow` (`selected`), with a check in the tile.
- `supporting` comparison line on `LumenCollapsingHeader`.
- `LumenSpace.fabClearance` so lists never sit under a floating button.

### Changed
- Swipe guidance: the easy gesture must be reversible; permanent deletion moves to details behind a confirm (catalogue updated).

## 2.0.0 — 2026-12-24

Redesign after the PIT review, generalised so every app can share one theme.

### Breaking
- One module split into `lumen-tokens`, `lumen-theme-compose`, `lumen-theme-views` and the optional `lumen-money`.
- Package resources renamed `lumen_*`; colour `accent` is now `attention`; Material `secondary` is a new sage tone (was saffron).
- `LumenTheme.extra` replaced by `LumenTheme.colors` (full palette), `LumenTheme.numeric`, `LumenTheme.elevation`, `LumenTheme.reducedMotion`.
- Display font is DM Sans (was Plus Jakarta Sans, which was never bundled).
- Compose BOM 2025.06.00; `material-icons-extended` is no longer forced on apps.

### Added
- `LumenMotion` tokens (durations, easings, springs, stagger) and a reduced-motion flag that follows the system.
- Motion components: rolling figures, collapsing header, swipeable list row with haptic threshold, bottom sheet with snap points, snackbar Undo, sliding nav pill with badge pop, fade-through, shared axis, swipe-between gesture, list enter stagger, new-item highlight, press scale, done check, skeleton shimmer, sunrise empty state, progress banner, pull to refresh, extended FAB.
- Inputs: choice chips, segmented control, text field with helper/error.
- Numeric text styles with tabular figures (Compose and Views).
- Six categorical tones with soft tile colours, stable per key.
- Elevation levels; 1 dp card border.
- Full Views support: text appearances, shape appearances and styles for button, card, chip, bottom navigation, navigation rail, app bar, text field, snackbar, bottom sheet, extended FAB, progress, dialogs.
- Animated splash icon (sun rises once, 600 ms) on Android 12+.
- Button `loading` state; top bar raises with a hairline on scroll.
- Catalogue app and `@LumenPreviews` (light, dark, 200 % text).
- Fonts bundled (OFL), version number and this changelog.

### Changed
- Dark raised surface #1A1E1C → #222826, dark overlay → #2A302E, dark divider → #3D4542 (≥1.5:1 on cards), light divider → #D2CEC3.
- Light primary-soft #D3EBE4 → #C4E3DA so selection reads against white.
- Top bar title names the screen; brand moves to splash and rail.

### Fixed
- `LumenTheme` now unwraps `ContextWrapper` to find the Activity, so status-bar icons switch inside wrapped contexts.
