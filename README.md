# Ionmatica

A client-side schematic-building assistant for **Minecraft Java 1.21.11 + Fabric**.

## Implemented in ionmatica-dev

- Modern Ionmatica dashboard (Right Shift) and live HUD.
- Start/pause control in the dashboard and an optional keybind.
- Optional Litematica discovery through reflection; no bundled Litematica dependency.
- Scans the active Litematica schematic world around the player and queues differing non-air block states.
- Searches the hotbar and main inventory for the required block item; moves a matching stack to the selected hotbar slot when needed.
- Attempts normal block interaction against a valid adjacent support face.
- Optional Baritone bridge through its public API for path requests; Baritone is not bundled.
- Live nearby scan/progress status.

## Runtime notes

- Install Litematica for placement scanning. The scanner currently inspects a 41×41 horizontal area and 33 vertical levels around the player; it refreshes as the player moves.
- Install Baritone separately for autonomous navigation. Without it, Ionmatica cannot walk the player to out-of-reach targets.
- Placement temporarily aims at the queued schematic block and routes the interaction through Litematica's own interaction-manager hook, allowing Easy Place to intercept it when enabled. If Easy Place is disabled or unavailable, Ionmatica falls back to a normal support-face interaction. Litematica's Easy Place setting and any required server protocol support still apply.
- The builder is experimental. Test in a single-player world or a server where automation is permitted. Block placement is limited by reach, support faces, available items, server rules, and block-specific placement behavior.
- It does not load .litematic files itself; it reads the currently active Litematica schematic world.

## Build

Requires Java 21 and Gradle 9.2.0.

Run: gradle build

GitHub Actions builds the mod on pushes to main and ionmatica-dev. Download the artifact from the latest successful workflow run.