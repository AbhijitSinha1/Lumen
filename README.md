# Lumen 2.4 — one theme for every app, on Android and the web

Lumen is a calm, legible design system: warm paper surfaces, one jade action colour, a saffron
"needs attention" signal, rounded geometry, 48 dp touch targets, and a physics-driven Living Motion
system so every app built on it feels responsive. Light and dark are designed separately. It is
app-neutral: the core knows nothing about any one product, so a finance app, a journal, a habit
tracker and a learning app built on it share one brand.

## Modules

| Module | What it is | Who adds it |
|---|---|---|
| `lumen-tokens` | Resources only: colours (light/dark + ambient glows), bundled fonts, spacing, radii, elevation, motion values, animated splash | Pulled in by the two theme modules |
| `lumen-theme-compose` | `LumenTheme { }`, `LumenMotionTier`, `LumenMotion`, and the full Living Motion component set | Jetpack Compose apps (recommended) |
| `lumen-theme-views` | `Theme.Lumen`: text appearances, shape appearances, widget styles, motion attributes | XML Views apps |
| `lumen-money` | Optional: Indian rupee formatting, amount kinds (debit, credit, refunded, transfer) | Apps that show money |
| `lumen-web` | `lumen.css` (CSS variables, light/dark/OS, type, springs, density), `lumen-tailwind.css` (Tailwind v4 `@theme`), `lumen-components.css` (status chip, gain/loss, ambient hero, live dot, cards, rows, nav), `lumen-motion.js` (optional zero-dep physics helpers), `lumen.tokens.flat.json`, WOFF fonts | Web apps |
| `tokens/` + `tools/generate.py` | The single source of truth. Every platform's colours and physics are generated from `tokens/lumen.tokens.json` | Theme developer |
| `catalog` | Demo app: Living Motion Lab, every component, light/dark, and a list screen exercising all motion | Developers |

Compose is the primary path; all Living Motion components are Compose. Views apps get the full static
look (colours, type, shapes, widgets, Material motion attributes) without custom animations.

## Web apps

```html
<link rel="stylesheet" href="lumen-web/lumen.css">
<link rel="stylesheet" href="lumen-web/lumen-components.css">
<script src="lumen-web/lumen-motion.js" defer></script> <!-- optional progressive enhancement (< 4 KB) -->
<html data-theme="dark" data-density="compact" data-motion="focused">
```

Tailwind v4: `@import "tailwindcss"; @import "./lumen.css"; @import "./lumen-tailwind.css";` then use
`bg-surface text-ink border-line bg-primary-soft text-gain font-display rounded-lg` — opacity modifiers work.
Chart libraries that can't read CSS variables (Plotly, Chart.js) read `lumen.tokens.flat.json` (`light`/`dark`
maps, `series`, `chart`, `motion`) or `getComputedStyle(document.documentElement).getPropertyValue('--lumen-cat-jade')`.

## Changing a token

Edit `tokens/lumen.tokens.json`, then run `python3 tools/generate.py`. It rewrites the Android colour XML,
`lumen_motion.xml`, `Color.kt`, `LumenMotionTokens.kt`, `lumen.css`, `lumen-tailwind.css` and the flat JSON,
so Android and web never drift. Run `python3 tools/verify.py` to check drift, contrast, PII, web bundle, and version parity.

## Add it to an app

```kotlin
// settings.gradle.kts — copy the lumen-* folders next to app/, or publish (below)
include(":lumen-tokens", ":lumen-theme-compose", ":lumen-money")

// app/build.gradle.kts
implementation(project(":lumen-theme-compose"))   // or ":lumen-theme-views" for XML apps
implementation(project(":lumen-money"))           // only if the app shows money
implementation("androidx.compose.material:material-icons-extended") // only if you need more icons
```

```xml
<!-- AndroidManifest.xml -->
<application android:theme="@style/Theme.Lumen.Starting.Post" android:enableOnBackInvokedCallback="true">
    <activity android:name=".MainActivity" android:theme="@style/Theme.Lumen.Starting"> … </activity>
```

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()          // sun rises once (600 ms), then hands off
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LumenTheme { App() } }
    }
}
```

Compose apps define `<style name="Theme.Lumen.Starting.Post" parent="android:Theme.Material.Light.NoActionBar"/>`
in their own `themes.xml`; Views apps get it pointing at `Theme.Lumen` automatically.

**Publishing for reuse:** each library module has `maven-publish`. Run
`./gradlew publishToMavenLocal` (or point it at GitHub Packages) and depend on
`com.lumen:lumen-theme-compose:2.4.0` instead of copying folders. Bump `LUMEN_VERSION` in
`gradle.properties` and add a CHANGELOG entry with every change.

## Brand rules (apply in every app)

- **One loud thing per screen.** The headline figure or title leads. Jade fills are for one small
  primary action; in dark theme, large actions use the soft container (`primaryContainer`).
- **Saffron means "needs your attention"** — badges, a flagged item. A saffron fill always carries dark
  text (a count, 7.6:1); a text-less dot uses `attentionInk`, because saffron alone is 2:1 on light surfaces.
  Never saffron text.
- **Categorical tones** (`LumenTone`: jade, indigo, plum, sky, olive, slate) tell kinds of things apart —
  categories, roles, tags, chart series. Never state, never saffron. Assign them by meaning (one tone per
  known category); unknown or unlabelled items use `Neutral` (`neutral_soft` / `on_neutral_soft`).
- **Rises and falls** always show an arrow and a sign (`LumenChange`, `.lumen-change` / `.lumen-gainloss`).
  Pick the meaning: a neutral quantity (a price you pay, a count) uses `changeUp` (calm warm) / `changeDown`
  (cool blue); the user's own value (P&L, balance, score) uses `gain` (green) / `loss` (red) with ▲ ▼.
- **States are not categories.** OK / Check / Action and Online / Degraded / Offline use `LumenStatusChip`
  (`.lumen-status`): neutral → `surfaceSunken` with 1 dp / 1 px `line` border, ok → `successStrong`, check → attention with dark text, action → danger.
- **Figures never use a monospace face.** Prices, quantities and times use Inter with tabular figures
  (`LumenTheme.numeric`, `.lumen-numeric`); columns align just as well and match the brand.
- **Density.** Comfortable (64 dp rows) everywhere touch is primary. Compact (40 dp rows, 12 dp padding) only
  with a fine pointer — desktop web, data tables, ChromeOS with a mouse. Touch targets never drop below 48 dp.
- **Navigation by window width.** < 600: bottom nav. 600–1199: labelled rail, 80 dp. ≥ 1200: persistent
  drawer, 240 dp. Phones' modal drawer is 300 dp. Same widths on Android and web.
- **Charts.** Series take the six tones in order; benchmarks `inkMuted` dashed; buy/sell or gain/loss
  markers use `gain`/`loss` plus a shape (▲ ▼); grid lines `chartGrid` (line at 40 %); axis text `inkMuted`.
- **Gestures stay reversible.** The easy swipe does something undoable (label, hide, archive, snooze);
  permanent deletion lives in details behind a confirm. Every gesture has a visible or TalkBack equivalent.
- **Lists clear the FAB.** Give a scrolling list under a floating button `LumenSpace.fabClearance` bottom padding.
- **Surfaces separate by border + elevation**: cards carry a 1 dp `line` border; light theme adds a
  shadow, dark theme steps the surface colour (page → raised → overlay).
- **Figures use tabular digits** (`LumenTheme.numeric`), with fractions muted.
- **Titles name the screen**, not the app. The brand lives in the splash, rail header and icon.
- **Motion explains change and responds to touch.** Use interruptible springs over fixed timers. Nothing loops except loading, active live-connection pulses, and subtle ambient hero light in Expressive mode.
- **Motion tiers.** Choose `Expressive` for consumer mobile workflows and `Focused` for dense desktop dashboards. Never override the user's system Reduced Motion setting.

## Tokens

Colours: `LumenTheme.colors` (every token) and `MaterialTheme.colorScheme` (Material slots).
Type: `MaterialTheme.typography` (DM Sans display, Inter body) and `LumenTheme.numeric`.
Shape: `MaterialTheme.shapes` (4 / 8 / 12 / 16 / 28 dp). Spacing: `LumenSpace`.
Elevation: `LumenTheme.elevation.level0…level3`. Motion: `LumenMotion`, `LumenTheme.motionTier`.

### Motion tokens (2.4 Living Motion)

| Token | Value | Used for |
|---|---|---|
| `snappySpring()` | stiffness 500, damping 0.85 (~260 ms) | Press feedback, toggles, multi-stage button morphs |
| `spatialSpring()` | stiffness 320, damping 0.88 (~360 ms) | Shared-element bounds, FLIP list placement, curve morphs |
| `expressiveSpring()` | stiffness 260, damping 0.65 (~520 ms) | Elastic expressive accents (used sparingly) |
| `AmbientBreathMs` | 3200 ms | Live-connection breathing halo |
| `CelebrationBurstMs` | 900 ms | Sunrise milestone ray burst (Expressive only) |
| `staggerDelay(i)` | 27 ms × i, first 8 items | Lists entering |

`LumenTheme(motionTier = …, reducedMotion = …)` follows the system "Remove animations" setting; when enabled, `LumenTheme.motionTier` is unconditionally forced to `LumenMotionTier.Reduced`.

## Components (lumen-theme-compose)

| Need | Component |
|---|---|
| Actions | `LumenButton` (5 styles, `LumenButtonState`: Idle / Loading / Done), `LumenExtendedFab` (shrinks on scroll) |
| Top of screen | `LumenTopBar` (raises on scroll), `LumenCollapsingHeader` (headline figure that collapses into the bar) |
| Navigation | `LumenBottomNav` (elastic liquid pill, badge pop), `LumenNavRail` (600–1199), `LumenPermanentNavDrawer` (≥1200), `LumenNavDrawer` (modal) |
| Lists | `LumenListRow` (press, lift, multi-select, threshold swipe blooms, `containerColor`, `supportingMaxLines`), `LumenTile`, `LumenSectionHeader`, `LumenListGroup`, `LumenRowDivider`, `LumenMaxWidth` |
| Figures & insight | `LumenRollingText`, `LumenChange` (neutral or gain/loss), `LumenSparkline`, `LumenFluidChart` (24-pt morph + magnetic haptic scrub + `livePulse`), `LumenBarRow`, `lumenChartColors` |
| States | `LumenStatusChip` (neutral / ok / check / action) |
| Questions | `LumenQuestionCard` (one-tap answers, suggested answer, threshold swipe bloom, `resetKey`, optional `onSkip`) |
| Status | `LumenStatusLine`, `LumenErrorBanner` |
| Details & choices | `LumenBottomSheet`, `LumenSharedContainer` + `Modifier.lumenSharedBounds`, `LumenChoiceChips`, `LumenSegmented` (liquid pill), `LumenTextField` (`onDone`, `leadingIcon`, `placeholder`), `LumenMenu`, `LumenOverflowMenu` |
| Feedback & milestones | `LumenSnackbarHost` + `showUndo()`, `LumenDoneCheck`, `LumenCelebration` (sunrise burst), `LumenInfoDialog`, `LumenConfirmDialog` |
| Loading & empty | `LumenSkeletonList`, `Modifier.lumenShimmer()`, `LumenEmptyState`, `LumenSunrise`, `LumenProgressBanner`, `LumenPullToRefresh` (Pull-to-Raise-Sun), progress bars |
| Motion helpers | `Modifier.lumenAmbientGlow`, `LumenFadeThrough`, `LumenSharedAxisX`, `Modifier.lumenSwipeBetween`, `lumenEnter(i)`, `lumenNewHighlight`, `lumenPressScale` |

`lumen-money` adds `LumenAmount` (₹ with Indian grouping, muted paise, `AmountKind`, optional custom `label`), `LumenRollingAmount` and `Inr` formatting helpers.

## Accessibility

Text meets WCAG AA (4.5:1) in both themes, including text over peak ambient glow (`ambient_glow_primary` / `ambient_glow_accent`) and dark `Neutral` tiles (`neutral_soft` / `on_neutral_soft`). Swipe actions are exposed as TalkBack custom actions; amounts and rolling figures have spoken descriptions; the progress banner is a polite live region. Check every screen at 200 % text and Reduced motion (`@LumenPreviews` in `Previews.kt`).

## Fonts and scripts

Bundled under SIL OFL 1.1 (licences in `licenses/`): **DM Sans** 600/700 for display, **Inter**
400–700 for body and figures. Both are Latin subsets including ₹ and other currency signs. Text in
other scripts (Devanagari, Kannada, Tamil …) falls back to the system font, which is expected.
To switch display font, replace the two `dm_sans_*` files and `lumen_display.xml`.
