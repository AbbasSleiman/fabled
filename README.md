# Fabled

Fabric starter codebase for Fabled 0.1.0, targeting Minecraft 1.21.1 and Java 21.

## Development

Install JDK 21 and import this directory as a Gradle project.

- Build: `./gradlew build` (Windows: `.\gradlew.bat build`).
- Development client: `./gradlew runClient`.
- Dedicated development server: `./gradlew runServer` (accept Minecraft's EULA before running a server).
- Built mod: `build/libs/fabled-0.1.0.jar`.

## Current scope

This is the initial project scaffold with common and client Fabric entry points.
Dialogue execution, world storage, networking, the creation tool, and screens are not implemented yet.

Read `AGENTS.md`, `ARCHITECTURE.md`, and `PIXEL_ART.md` before extending the project.
Keep shared Java and server code in `src/main/java/dev/fabled` and client-only code in `src/client/java/dev/fabled/client`.
Add feature packages as their implementations are introduced.
