---
name: glass-style
description: The glass look of the Quran app, taken from the owner's portfolio (aarundn) - frosted glass over soft blue light, a blue sun behind folder cards, and heavy Thmanyah titles. Use when designing or changing a screen, card, title, onboarding picture or Figma layer in this style, in Figma or in Compose.
---

# Glass style

The look of the portfolio in the colors of the app. It lives on the branch `design/glass-style`: `master` keeps the flat design.

- Source of the look: `../aarundn/aarundn-live/src/shared/theme/theme.css` and `src/shared/ui`.
- Source of our version: the part "glass style" in `figma-plugin/code.js`. The Figma command "Build glass style" draws it on its own page and replaces only what it drew before.

## Rules

1. **Colors do not change.** Use the palette of the app. Light, glass and edges are `primary` and `background` at a lower opacity, never the navy of the portfolio. Dark screens use the dark values of the same two.
2. **The Quran comes first.** The pages of the Mushaf have a plain background: no light, no gradient, no sun. Ayah text keeps its own fonts, and is never stretched, tilted for decoration inside a reading screen, or changed.
3. **One sun on a screen**, half hidden behind the main card. It marks the most important thing.
4. **No grid**, on any screen. The owner does not want the grid of the portfolio here.
5. **Big words, few words.** One heavy title on a screen, then quiet text.

## Building blocks

| Block | Values |
|---|---|
| Light | Blurred `primary` ellipses in the corners at 26-34%. None on the Mushaf |
| Sun | Solid `primary` circle with a blurred copy around it, 1.35 times larger, at 50%. The copy lies behind the whole screen, so the app bar does not cut it |
| Glass card | `background` 50% + `primary` 10% + fine grain, background blur 26, corners 20 |
| Glass bar or sheet | The same with `background` 93%, because it covers other content |
| Glass edge | 1.5 px: `primary` 40%, with white shining at the top left and bottom right. In dark the white is at 35% |
| Selected | `primary` 20% and a solid `primary` edge |
| Folder card | Glass with a 48 px tab at the start side. The tab names the card, in `primary` with an icon |
| Icon tile | Solid `primary` square with round corners (12, or 20 when large) and an `onPrimary` icon |
| Buttons | Corners 12. Main: `primary`. Second: clear glass with a 1.5 px text-colored edge |

Blur radius is the one of Figma. In CSS and Compose it is about half: 13.

## Text

| Use | Font | Size / line |
|---|---|---|
| Onboarding title | Thmanyah Serif Display Black | 52 / 68 |
| Screen greeting | Display Black | 40 / 56 |
| Surah name | Display Black | 32 / 48 |
| Section and bar titles | Display Black | 22 / 32 |
| Names in lists, tabs of folders | Display Bold | 18 / 28 |
| Everything else | Thmanyah Serif Text Regular, Bold | 16, 14, 12 |

- Stretch a letter with `ـ` in the large titles only, two or three in a word, as in `اقـــرأ`. Never in Quran text or in text that is searched or read by a screen reader: in the app give those titles a plain content description.
- No letter spacing.

## Onboarding

The picture stands in its light in the upper half. The title and its message are centered between the picture and the page dots, and the dots have the same space above and below. One button is at the bottom. The pictures are made of layers, not images:

1. Read: one Mushaf page in Hafs and in Warsh, in front of the sun, fading into the title.
2. Listen: the real components of the app - the chosen reciter, the ayah being recited and the player. Nothing decorative around them.
3. Prayer: a glass heart over the sun, with a small blue heart.

One soft blue line joins the three: out of the Mushaf, below the player and up to the small heart. It stays behind the pictures and above the title.

## In the app

Everything is in `common/components`; do not draw the effect again in a screen.

- `QuranScaffold` or `Modifier.screenLight()`: the background of a screen. The Mushaf reader does not use them.
- `Modifier.glass(selected)`: a card. `Modifier.glassRow(first, last)`: a row of a list that lies on one card.
- `Modifier.glassBar()` and `glassBarColor()`: bars, sheets and the menu.
- `FolderCard`: the main card with its tab and sun. `glassPaint()`: glass of any outline, as in the onboarding.
- `StretchedTitle`: a title with kashida, which TalkBack reads without it.
- Nothing is blurred live. The light is already soft, so clear glass looks the same on all Android versions and lists stay fast.
- The four Thmanyah files in `res/font/thmanyah_*.otf` may be used but not shared, and the repository is public: never commit them. Without them the app does not compile.
