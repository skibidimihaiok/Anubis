# Ionmatica

A client-side schematic-building assistant for **Minecraft Java 1.21.11 + Fabric**.

## Current milestone

- Rebranded the starter project as Ionmatica.
- Right Shift opens a custom dark dashboard (not a vanilla/OptiFine-style menu).
- Compact HUD overlay with status and progress display.
- HUD visibility toggle in the dashboard.
- Optional-mod metadata hints for Litematica and Baritone.

## Planned integration

1. Read the active Litematica placement and identify missing target states.
2. Build a safe placement queue and count required blocks.
3. Select matching hotbar/inventory stacks.
4. Use Litematica Easy Place when available, with normal interaction as fallback.
5. Use Baritone for route planning and movement, with a manual navigation fallback.
6. Track placed blocks and expose pause/resume/progress in the HUD.

**Important:** The current commit is the UI and client foundation. Automatic schematic scanning, movement, inventory selection, and placement are not implemented yet. Do not treat this build as an automatic printer.

## Build

Requires Java 21 and Gradle 9.2.0.

```bash
gradle build
```

The GitHub Actions workflow builds the mod on pushes to `main` and manual dispatches. For development, merge the `ionmatica-dev` branch after reviewing its build.
