# Working on Fabled

Fabled (`fabled`) is a no-code narrative and adventure creation framework for Minecraft. Its primary audience is adventure-map makers and modpack creators without programming knowledge. The initial release is **0.1.0** for **Minecraft 1.21.1**, **Fabric**, and **Java 21**.

## MVP scope

Build only dialogue creation and play. Operators author and assign reusable conversations in a form-based editor. Players interact with vanilla and modded entities where technically possible, with linear paths, choices, loops, and endings. Store authored content per world and support multiplayer from the first implementation.

The MVP excludes quests, rewards, objectives, conditional responses, response-triggered commands or external actions, public integration APIs, persistent player progression, NPC management or permanent entity behaviour settings, third-party themes, visual node editors, and additional loaders or Minecraft versions. Ship an empty conversation library.

## Before implementing

- Read this file and [ARCHITECTURE.md](ARCHITECTURE.md). Read [PIXEL_ART.md](PIXEL_ART.md) before changing any UI, theme, texture, or item artwork.
- Inspect the current code and resources before changing them. Reuse existing behaviour and structure where they serve the request. Preserve unrelated functionality and existing world data.
- Keep changes within the requested scope. Treat proposals and open decisions in the architecture guide as distinct from confirmed requirements. Update the relevant guide when an architectural decision changes.

## Implementation rules

- Apply clean code and SOLID principles through clear ownership of state and responsibilities. Prefer small classes and methods, meaningful domain names, and consistent feature packages. Use brief comments for non-obvious behaviour or constraints.
- Keep client input and rendering separate from server gameplay. The server owns dialogue execution, authorization, assignments, and sessions. Validate client requests before reading or changing protected state.
- Handle expected failures explicitly. Release session locks and temporary behaviour changes on every exit path, including partial setup and disconnects. Keep the last valid data available when a save fails.
- Prefer existing Java, Minecraft, and Fabric capabilities when they fit. Add abstractions and dependencies only to meet a concrete need. Optimize when evidence warrants it.
- Put interface labels, item names, keybind labels, and user-facing errors in localization resources under `assets/fabled/lang/`. Preserve creator-authored dialogue as world content.
