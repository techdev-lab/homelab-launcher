# Launcher settings: design note

[English](SETTINGS_GLASS.md) · [العربية](SETTINGS_GLASS.ar.md)

Describes the screen of 4.0.0: a section rail and tiles. It replaces the glass tabs and rows of 3.0.0. The settings,
their keys and what they save are unchanged.

## Layout

- **Rail** at the start side (the right on the Arabic screen): one item per section, each with an icon on a coloured tile.
- **Content**: the section title, one explanation line that follows focus, and a grid six columns wide. One tile holds one
  setting. A section that is taller than the screen scrolls by whole rows, with an arrow above or below it for the rows hidden on that side.
- A still background (an indigo base with three soft glows), translucent tiles with rounded corners, no blur and no scaling.
  The focused tile or rail item turns cream with dark text at once.

| Section | Tiles |
|---|---|
| Look | Wallpapers (pictures), language, plain colour (dots), home look, clock, text size, tile corners, wallpaper dim, digits, seconds per scene, follow the sun, top shade, one switch per scene |
| Dock and cards | Dock position (with a drawing), dock style, apps per row, favourite clubs (online build only), hidden apps, one switch per card |
| Prayer and Ramadan | Prayer method, Asr, prayer alert, Hijri date, Ramadan start |
| Motion | Motion |
| System | Remote buttons, follow theme, default home, TV settings, check for updates |

## Keys

- **On the rail**: Up and Down choose a section and show it. OK, or the key toward the content, goes to the tile that had
  focus last in that section. The screen opens on the language tile.
- **On the tiles**: the four arrows move between tiles. The key toward the rail goes one tile back and, from the first tile
  of a row, to the rail. Nothing wraps.
- **A switch** flips on OK. **An action** (a list, another screen) opens on OK.
- **A tile with several values** opens on OK. Left and Right preview, OK saves, Back cancels. Moving alone never changes a
  setting. A saved value that is not in the list (possible from `config.json`) stays until Left or Right is pressed.
- Back with no tile open closes the screen.

The launcher does not declare RTL support, so the screen mirrors itself in code: columns are counted in reading order and
the two horizontal keys swap.

## Code and tests

`SettingsNav` (pure Java) holds the grid, the keys, the remembered tile and when OK saves; `RowWindow` decides which whole
rows show; `DockSketch` draws the dock layout. JVM tests: `SettingsNavTest`, `RowWindowTest`, `DockSketchTest`.

The wallpaper pictures are decoded small, off the UI thread, once per process. There is no new library or permission.

## Not checked yet

This layout has not been tried on a TV. The screenshots in `docs/screenshots` show the earlier screen.
