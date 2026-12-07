# B02 design system — proposed native contract

This is a blueprint draft for a Material 3 Android app, not a Compose theme or a visual
inspection. `design_tokens.json` is machine readable. The B02 phase card requires colors,
type, grid, spacing, icons, motion, component variants and contrast evidence. The original
visual rule asks for navy and teal starting values, while the earlier B02 overview names a
blue `#0B5FFF` action. The original visual rule has precedence for this proposed brand;
the blue overview remains a recorded discrepancy until the design review. The same B02
overview suggests a 300ms page transition; the detailed UI prompt line 69 calls for a
provisional 180–240ms range, so the draft token uses 220ms. Low-end device testing may
change these values. Color alone
never expresses money, payment verification or safety status.

## Brand and layout

Primary action uses deep navy in light mode and light text on navy in dark mode. Teal is
reserved for emphasis and selected state, not a synonym for paid. Surfaces are white/ivory
and near-black/slate. Error colors are separate from income and expense semantics. System
sans-serif with Hindi glyph coverage; all financial figures use tabular digits. The type
scale, spacing and motion values live in the JSON token file. Text scales to 200% without
fixed-height containers. Respect system bars, cutouts, keyboard and edge-to-edge insets.
Use compact bottom navigation; expanded width uses a rail with a two-pane list/detail
layout. Window size drives layout, not a device name. Phone gutter 16dp; expanded 24dp;
cards 16dp padding; radii 8dp inputs/chips, 12–16dp cards/sheets. Minimum target 48dp,
64dp for conductor issue/destination controls. 2dp visible focus ring. Icons are vector
line forms with filled selected state and descriptive labels; no decorative emoji.

## Component contract

The 32 B02 components C-01–C-32 in `B02-DESIGN-SYSTEM.md` are the inventory. For each
screen contract specify default, pressed, focused, disabled, loading, empty, error, large
text, keyboard and RTL behavior where meaningful. A status pill pairs icon and text. Forms
have persistent labels, hints, required cues and field-specific recovery. Amount input
parses integer paise and never uses binary floating point. Date, selector, sheet and dialog
focus returns to the launch control on dismissal. A chart always has an equivalent table.
Seat maps offer a list alternative. Printer status distinguishes connected, disconnected,
queued, sent, confirmed only if acknowledged, unknown and failed. An offline icon must not
imply pending cloud synchronization when no cloud account exists.

Destructive confirmation names the object and consequence. An undoable action has an undo
message; a posted financial event uses a linked reversal, never an undo that erases history.
Keep cached data visible while refreshing; show an inline error and retry when an operation
fails. Reduced motion uses at most an 80ms fade, with no information conveyed solely by
animation. The Android system animation scale takes precedence, including disabled animations;
the 80ms value is only an upper bound when the user has requested reduced motion.
Accessibility semantics include name, role, value/state, logical focus order,
TalkBack announcements for important status changes and non-gesture alternatives.

## Computed contrast checks

The ratios below use WCAG relative luminance for these exact token pairs. Normal text
target is at least 4.5:1; essential nontext boundaries and large text at least 3:1.

| Foreground / background | Ratio | Use |
|---|---:|---|
| Light onSurface / surfaceContainer | 14.04:1 | Body |
| Light onSurfaceVariant / surfaceContainer | 5.55:1 | Secondary |
| White / light primary | 14.22:1 | Primary action |
| White / light accent | 4.96:1 | Teal accent label |
| White / light danger | 5.60:1 | Error label |
| Dark onSurface / dark surface | 15.06:1 | Body |
| Dark onSurfaceVariant / dark surfaceContainer | 11.23:1 | Secondary |
| Dark accent / dark surface | 9.93:1 | Accent text |
| Dark danger / dark surface | 6.98:1 | Error text |

These are arithmetic checks for selected pairs, not a complete theme audit. In particular,
disabled, outline, success, warning, focus, chart and selection pairs still need tokens and
measured ratios; color contrast against every actual Compose surface and system UI is not
yet tested. Before B02 gate, review full component variants, Hindi and RTL layouts, 200%
font, keyboard/TalkBack focus and compact/expanded captures in light, dark and system mode.
No screenshot fixture, emulator or device capture exists in this environment.
