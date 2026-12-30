# Fabled

Fabric starter codebase for Fabled 0.1.0, targeting Minecraft 1.21.1 and Java 21.

## Development

Install JDK 21 and import this directory as a Gradle project.

On Windows, install JDK 21 with `winget install --id EclipseAdoptium.Temurin.21.JDK --exact`.
Restart your terminal and IDE after installation so they see the installed JDK.

The Gradle daemon is configured to discover and use a local JDK 21 through
`gradle/gradle-daemon-jvm.properties`. Compilation also targets the Java 21 toolchain.
Java 17 or 25 can remain installed; no machine-specific JDK path is committed.
In IntelliJ, select JDK 21 under Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM.

Verify the daemon JVM with `.\gradlew.bat --version`, then build with `.\gradlew.bat build`.
If an old daemon is still running, stop it with `.\gradlew.bat --stop` before rebuilding.

- Build: `./gradlew build` (Windows: `.\gradlew.bat build`).
- Development client: `./gradlew runClient`.
- Dedicated development server: `./gradlew runServer` (accept Minecraft's EULA before running a server).
- Built mod: `build/libs/fabled-0.1.0.jar`.

## Current scope

Villagers now have server-selected contextual speech bubbles shared with nearby players.
Sleeping villagers stay silent. Speech does not interrupt vanilla movement or trading.

- Ten categories: greeting, trade invitation, trading, successful trade, unavailable trade,
  working, wandering, socializing, bedtime, and danger.
- Fifty bundled English sentences, with no immediate repeat within a category.
- Ambient intervals of 30–60 seconds, a minimum 20-second gap between any two remarks,
  four-second bubbles, a 24-block audience radius, and a five-block approach radius.
- At most three active bubbles within any nearby player's audience radius.
- Reactions during cooldown are discarded; reactions blocked by crowding expire after three seconds.
- Opening trading triggers the trading category; selecting an exhausted offer triggers unavailable trade.
  Reactions share the same cooldown, so rapid trading does not spam bubbles.
- The entire sentence appears together, with a brief fade and small upward entrance movement.
- Press **F7** (rebindable in Controls > Fabled) to open customization. Select Dark, White, or Acacia
  to preview it, then click Apply to save. Closing with Done, Escape, or F7 discards unapplied changes.
- Theme preferences are saved locally in `config/fabled-client.json` and retained across worlds.
- Speech font sizes are Small (80%), Medium (90%), and Large (100%, the original size).
  Preview changes immediately; Apply saves both theme and font size. Existing preference files default to Large.
  Sprite borders and tails keep their native size while bubble bodies fit the scaled text.
- Theme textures use nearest-neighbour filtering with no mipmaps, and settings labels have no text shadows
  so the White palette stays crisp.
- Speech uses the selected theme's textures and text color. If either texture is missing, nothing is drawn.
  The settings screen shows the palette and an artwork-pending notice. No placeholder bubble is substituted.

Speech entries live in `src/main/resources/data/fabled/speech/villager.json` as translation keys.
English sentences live in `src/main/resources/assets/fabled/lang/en_us.json`.
The dictionary is reloadable with server data packs (`/reload`); invalid reloads retain the last valid dictionary.
Replacing the same dictionary path can customize villagers, but generic entity dictionaries and a public mod API
are future decisions. Ambient speech is separate from authored conversations and is not saved as world progress.

Textures: `assets/fabled/textures/gui/speech/bubble_dark.png` (9×9, three-pixel nine-slice borders)
and `bubble_tail_dark.png` (7×4). Artwork and editable sources remain under `art/speech_bubbles/`.

Run automated dictionary and scheduling checks with `./gradlew test`.

Theme suffixes are `dark`, `light` (the White theme), and `acacia` for matching body/tail sprites.
Settings use the supplied panels and button state artwork under `textures/gui/settings/`.

For an in-game check, use a village or summon a villager, approach within five blocks, then wait
at least 20 seconds between testing work/trading reactions. Villagers need a profession and offers to trade.
Check with two nearby clients that the selected line is shared, and check sleeping and out-of-range villagers.

Authored dialogue execution, world storage, the creation tool, and editor screens are not implemented yet.

Read `AGENTS.md`, `ARCHITECTURE.md`, and `PIXEL_ART.md` before extending the project.
Keep shared Java and server code in `src/main/java/dev/fabled` and client-only code in `src/client/java/dev/fabled/client`.
Add feature packages as their implementations are introduced.
