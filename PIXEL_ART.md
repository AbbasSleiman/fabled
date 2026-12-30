# Fabled visual guide

Use minimalist fantasy pixel art with the clarity and proportions of Minecraft's interface. Let the dialogue and controls carry the screen. Use ornament sparingly and avoid smooth gradients, unnecessary animation, competing accents, and inconsistent outlines.

## Themes

Both themes share identical layouts, shapes, dimensions, and interaction patterns. Use the same role for the same element in either palette.

| Purpose | Dark | Light |
| --- | --- | --- |
| Background | `#17191F` | `#DCD6CA` |
| Surface | `#272B34` | `#F5F0E6` |
| Border | `#464D5C` | `#AAA294` |
| Accent | `#C6A56D` | `#967444` |
| Text | `#EEE8DA` | `#34312C` |

Use background for the panel base, surface for grouped controls, and border to define edges. Reserve accent for focus, selection, and the primary action. Use the text color over the background or surface for small labels. Check legibility in both themes over bright and dark in-game scenes. Reinforce state with a border, shape, indicator, or label so meaning survives without color.

## Rendering and layout

- Align artwork and borders to whole GUI pixels. Use nearest-neighbour sampling and consistent integer scaling where possible. Keep edges crisp at supported Minecraft GUI scales.
- Use native Minecraft typography. Keep names, labels, and dialogue as rendered text. Allow text to wrap and controls to accommodate longer translations.
- Use consistent edge thickness, corner treatment, padding, and icon alignment across screens. Establish spacing from the actual layouts. Check both themes at common GUI scales and smaller window sizes.
- Use transparent PNGs where sprites need empty space. Draw simple reusable fills and borders in the UI when practical. Determine source texture dimensions after the corresponding screens or items are designed at their intended scales.

## Interface elements

| Element | Direction |
| --- | --- |
| Dialogue panel | Anchor it at the bottom. Give the speaker identity, body text, and response controls distinct positions. Allow text and responses to wrap and stay usable without placing crowded overlays over the scene. |
| Editor | Use clear field labels, grouped inputs, and consistent rows for nodes and responses. Keep focused inputs, selected rows, and inline errors easy to distinguish. |
| Entity portrait | Fit the rendered head into a consistent frame without stretching it. Keep the name readable and place it in the same hierarchy when a portrait is unavailable. |
| Icons | Use a simple silhouette, a consistent outline weight, and recognizable shapes at the intended scale. Pair unfamiliar symbols with a label. |
| Creation tool | Give the item a recognizable silhouette and a restrained accent. Check it against common inventory backgrounds at the intended display size. |

Keep button bounds, text positioning, and hit areas consistent across states.

| State | Treatment |
| --- | --- |
| Default | Surface fill, clear border, readable label |
| Hovered | Highlight the border or surface while retaining label contrast |
| Pressed | Add a distinct inset or darker state treatment with stable button geometry |
| Disabled | Reduce emphasis while keeping the label legible and suppressing interactive highlights |

Keyboard focus should have a visible outline independent of hover.

## Texture organization

Use lowercase `snake_case` names describing each asset's role. Prefer shared assets across themes. Add theme or state suffixes only when separate artwork is needed.

| Resource path under `src/main/resources/assets/fabled/` | Contents |
| --- | --- |
| `textures/gui/dialogue/` | Dialogue panel and related sprites |
| `textures/gui/editor/` | Editor-specific sprites |
| `textures/gui/widgets/` | Shared controls and icons |
| `textures/item/` | Creation tool sprite and any future approved item textures |

Introduce these directories when their first asset is needed.
