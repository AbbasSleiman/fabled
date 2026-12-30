# Fabled architecture

## Confirmed requirements

- **Dialogue.** Support vanilla and modded entities where technically possible. Support linear and branching dialogue, multiple-choice responses, transitions to earlier nodes, loops, and multiple endings. Each entity can have one assigned conversation and each conversation can be reused across entities. Every session begins at the initial node. Start with no predefined conversations and keep no persistent player progression.
- **Authoring.** A custom tool lets server operators right-click an entity to open a form-based management screen. Operators can create, edit, assign, reuse, and unassign conversations without writing code.
- **Storage.** Keep definitions and assignments separate in human-readable, manually editable JSON within the Minecraft world save. Use stable identifiers and validate data before loading or saving. World content belongs to its save.
- **Playback.** A dedicated rebindable key starts interaction with the targeted entity. A bottom-screen panel shows the entity's rendered head portrait and/or name. Prevent voluntary player movement, stop the entity's movement, turn it toward the player, and suppress aggression toward that player for the session. Restore normal behaviour on exit. Handle manual close, either participant's death, player disconnect, entity unavailability, and excessive separation.
- **Multiplayer.** The server owns permissions, assignments, execution, and sessions. It validates relevant requests and allows at most one session per player and one player per entity. Release locks and temporary behaviour changes on every exit path.

See [AGENTS.md](AGENTS.md) for release targets and MVP exclusions.

## Proposed design

All choices in this section are proposals for the Fabric MVP. The last section lists details that still need a decision.

### Project structure

Use a single Fabric project. Under the eventual base Java package, group code by responsibility.

| Package | Responsibility |
| --- | --- |
| `dialogue` | Java-only definitions, graph validation, and transition resolution |
| `server.dialogue` | World storage, assignments, operator edits, and active sessions |
| `server.entity` | Entity lookup, interaction eligibility, and temporary behaviour controls |
| `network` | Payload definitions and codecs. Register handlers on their owning side |
| `item` | Dialogue creation tool registration and entity-use entry point |
| `client` | Keybind, dialogue panel, editor, portrait rendering, and theme |

Keep client-only types out of dedicated-server loading paths. Use `src/main/resources/assets/fabled/` for localization, item models, and textures. Keep Fabric entry points, lifecycle hooks, and Minecraft adapters at the integration boundary. Plain Java dialogue data and rules can be reused if NeoForge, Forge, or other Minecraft versions are added later. Revisit shared modules when a port is planned.

### Dialogue model and validation

| Record | Proposed fields and rules |
| --- | --- |
| Conversation | Stable ID, editor title, initial node ID, and node collection |
| Node | Conversation-scoped stable ID, authored text, and either a direct transition or an ordered list of responses |
| Response | Stable ID within its node, authored label, and destination |
| Destination | A node ID within the same conversation or an explicit end |
| Assignment | Persistent entity UUID as the world-scoped key and a conversation ID as the value |

A direct transition advances on Continue. A response advances when the player selects it. An end destination closes the session when chosen or acknowledged, so the final line stays visible. Resolve one transition per accepted input. Graph edges may point backward or form cycles. Keep identifiers independent of titles, text, ordering, and runtime entity IDs.

Validate parsed data and proposed edits with the same server-side rules. Check schema version, required fields, uniqueness and scope of IDs, existence of the initial node, valid node transition shape, valid destination references, and one assignment per entity referencing an existing definition. Validate the submitted data as well as the resulting world snapshot. Accept cycles. Report errors by file and field or by editor field and entity or conversation ID as applicable.

### World storage and authoring

- Resolve storage from the server's active save root. Use proposed paths `fabled/conversations.json` and `fabled/assignments.json` with readable UTF-8 and explicit schema versions. Load and validate both files as one snapshot when the world opens. A new save starts empty. If startup data is invalid, disable dialogue access for that save, report the cause, and preserve the files for manual repair. Stop sessions and clear world-owned state on shutdown.
- Commit definition edits and assignment changes as separate operations. Write the changed file through a temporary sibling and atomic replacement where supported. Publish the new in-memory snapshot and acknowledge success only after the write succeeds. A failed write preserves the previous active snapshot. Manual file edits are read on the next world load.
- Resolve an assignment using the target entity's persistent UUID. Multiple entities can reference the same definition, and editing that definition affects their future sessions. Unassigning removes only that entity's record. An unloaded entity retains its assignment.
- Handle tool use on the server. Verify operator status, held tool, and current reachable target before opening the editor. Bind the editor to that player and target, and recheck authorization and target validity whenever it reads protected data or saves. Invalidate the editor context on close, disconnect, or loss of eligibility. Compare submitted revisions against server state to prevent one operator's stale draft from overwriting another's edit.
- Give creators a node list, text and response fields, an initial-node selector, destination selectors, and assignment controls. The client keeps drafts and shows field errors. The server validates and commits definitions or assignment changes. Creators select named nodes and conversations without entering identifiers or editing JSON.

### Sessions and entity behaviour

1. The client reads the configured keybind and requests interaction with its targeted entity. The server resolves the target in the player's current dimension and checks availability, eligibility, range, and assignment. It reserves the player UUID and entity UUID together on the server thread. Either participant being busy rejects the request.
2. The session holds a generated session ID, the two participant IDs, an immutable conversation snapshot, the current node, and a monotonically increasing step number. Apply both participants' temporary controls before opening the panel. Roll back the acquired controls and locks if setup fails. Active sessions may finish on their snapshot while edits affect later sessions.
3. Gate voluntary movement on the client and enforce it on the server while preserving involuntary movement such as knockback. Stop the entity's own motion and navigation, orient it toward the player, and suppress targeting and attacks directed at that player. Scope each change to the session and restore any flags or controls Fabled changed. Avoid persistent AI changes and forcing chunks to stay loaded. Reject the session if the entity cannot be controlled safely through the supported hooks.
4. Route manual close, end transitions, death, disconnect, entity removal or unload, dimension changes, excessive distance, server stop, and unexpected session errors through one idempotent close operation. Remove session-owned controls and release both locks even if a restoration or notification fails. Notify the client when connected and clear its panel and input restrictions on session termination or world exit.

### Networking, screens, and themes

- Use Fabric play payloads for start, advance or select, close, and editor requests. Send authoritative session state and edit results back to the requesting client. Send players the current node and available controls. Reserve editable definitions for authorized operators.
- Bound payload sizes and collection and text lengths. Derive the player from the connection and handle state mutations on the server thread. Verify request shape, entity validity, and permissions for the operation. Check session ownership, matching step number, and available action before resolving transitions. The step number rejects stale or repeated choices even when a loop returns to the same node. Use localized feedback for expected failures and log unexpected failures with useful context.
- Render the bottom dialogue panel and form editor client-side using shared widgets. Prefer the entity name with a rendered head portrait where supported. Use the name alone if the renderer is unavailable or incompatible.
- Define one client-side palette per built-in theme and share widget geometry, state styling rules, and rendering code across them. [PIXEL_ART.md](PIXEL_ART.md) owns the palette values and visual rules.

## Open decisions

| Area | Decision needed |
| --- | --- |
| Interaction | Default key, reach and line-of-sight checks, and distance for closing an active conversation |
| Entity compatibility | Fabric hooks for movement and player-specific aggression across vanilla and modded entities, treatment of externally displaced entities, and when to remove assignments for permanently removed entities |
| Data and protocol | Exact ID formats for definitions and graph records, schema and payload limits, and handling filesystems without atomic replacement |
| Presentation | Supported head portrait rendering paths, default theme, and how players select and retain their theme |
