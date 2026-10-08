# Platforms

Flatbird is one system on three platforms. The tokens, the type scale, the copy rules and the content components are the same everywhere; the controls, navigation and gestures are the platform's own. A Flatbird screen should feel like it belongs on the device it is on and still be recognisably Flatbird when the three are side by side.

## What is shared

Every colour, spacing, radius, size, breakpoint and timing token, in both themes. The type scale by name and size. The icon set. The message tones and the rule for choosing between Banner, Callout, InlineMessage and Badge. The voice. The mark.

## What follows the platform

**Navigation.** iOS: a navigation bar with a large `title-1` that collapses to `title-3`, back by swipe, a tab bar for top-level sections. Android: a top app bar, predictive back, a navigation bar (compact) or rail (expanded). Web: a top bar with the small mark and the section name, a sidebar from `bp-expanded`.

**Controls.** Use `UIButton`/`UITextField`/`UISwitch`, Material `Button`/`TextField`/`Switch`, and the web components in the bundle. Style each from the tokens: `ink` primary fills, `line-strong` outlines, `ember` for the on state and the focus ring, `radius-md` corners, `size-control-md` (40) as the default height and `size-control-lg` (48) for the primary action on phones. On Android the minimum target is 48dp, so pad `size-touch` to 48 there.

**Text.** Apple platforms ship Helvetica Neue: use it, and respect Dynamic Type by mapping the scale to text styles (`display`→largeTitle, `title-1`→title1, `title-2`→title2, `title-3`→headline, `body`→body, `body-small`→subheadline, `caption`→caption1, `label`→footnote). Android does not ship Helvetica: use Roboto at the same sizes and weights, or bundle a licensed Helvetica Now if the product owns one — either way, respect font scale. Web: the stack falls through Helvetica Neue → Helvetica → Nimbus Sans / Liberation Sans → Roboto → Arial. Never load a webfont to imitate Helvetica.

**Lists and tables.** iOS: inset-grouped `UITableView`/`List` with the same row anatomy (leading, title, description, meta, chevron). Android: Material lists with the same anatomy. Tables exist on the web and on expanded screens; on compact screens a table becomes a list with its two most important columns as title and meta.

**Sheets and dialogs.** Bottom sheets on phones (`radius-xl` top corners, `shadow-sheet`, `scrim`), centred dialogs from `bp-medium` (`radius-lg`). Destructive confirmations put the `danger` action second and name what will be destroyed.

**Motion.** `duration-quick` / `base` / `slow` with `ease-standard` in and `ease-exit` out; honour Reduce Motion (iOS), Remove animations (Android) and `prefers-reduced-motion` (web) by replacing movement with a fade.

**Theme.** Both themes ship in every build. Follow the system appearance by default (`light` for light, `dark` for dark) and offer a per-app override (System / Light / Dark) in settings; remember the choice per device. Never ship one theme only, and never invert colours to fake the other theme — every token has its own value in both.

## Switching theme

`tokens.css` declares the light values on `:root` and the dark values under `[data-theme="dark"]`, so the theme is one attribute on the root element. To follow the system and allow an override on the web:

```html
<script>
  (function () {
    var saved = localStorage.getItem('flatbird-theme'); // 'light' | 'dark' | null (= system)
    var dark = saved ? saved === 'dark' : matchMedia('(prefers-color-scheme: dark)').matches;
    document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light');
    matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function (e) {
      if (!localStorage.getItem('flatbird-theme')) document.documentElement.setAttribute('data-theme', e.matches ? 'dark' : 'light');
    });
  })();
</script>
```

Also set `<meta name="color-scheme" content="light dark">` so form controls and scrollbars follow. On iOS the two themes are the Any/Dark appearances of the colour assets and `overrideUserInterfaceStyle` is the override; on Android they are `values/` and `values-night/` with `AppCompatDelegate.setDefaultNightMode`. Switching is instant — no cross-fade.

## Consuming the tokens

Web: load `tokens.css` and `components/bundle.css`, then use `var(--token)` and the type-style classes; the React bundle exposes `window.Flatbird`. iOS: generate a colour asset catalog with Any/Dark appearances from the two themes and a `Spacing`/`Radius` enum from the other families. Android: generate `colors.xml` in `values/` and `values-night/`, `dimens.xml` for spacing and radius, and a `Typography` from the type scale. One source, three generated outputs; hand-copied values drift.
