# Fabled theme artwork prompt

Create and install theme artwork for Fabled's speech bubbles and customization screen.

Project: `C:\Users\abbax\Documents\ChatGPT\Fabled\fabled-mod`

Read AGENTS.md, ARCHITECTURE.md, and PIXEL_ART.md in the parent Fabled directory.
Inspect the existing runtime textures and editable artwork before making changes.

Create three consistent themes:

- White: background #DCD6CA, surface #F5F0E6, border #AAA294, accent #967444, text #34312C.
- Dark: background #17191F, surface #272B34, border #464D5C, accent #C6A56D, text #EEE8DA.
- Acacia: background #30231D, surface #493126, border #80533A, accent #D58B45, text #FFF0DB.

Keep identical geometry across themes. Use restrained fantasy pixel art consistent with Minecraft,
transparent corners, crisp pixel edges, and nearest-neighbour sampling. Never bake text into sprites.

Runtime speech textures belong in `src/main/resources/assets/fabled/textures/gui/speech/`:

- `bubble_<suffix>.png`: 9 by 9 pixels, three-pixel nine-slice borders, five-pixel text padding.
- `bubble_tail_<suffix>.png`: 7 by 4 pixels, unscaled, centered at body bottom minus one pixel.

Use `dark`, `light` (White), and `acacia` as suffixes. Preserve existing compatible names.

Runtime customization textures belong in `src/main/resources/assets/fabled/textures/gui/settings/`:

- `panel_<suffix>.png`: 13 by 13 pixels, four-pixel nine-slice borders, ten-pixel content padding.
- `button_normal_<suffix>.png`: 9 by 9 pixels, three-pixel borders.
- Matching `button_hovered_`, `button_pressed_`, and `button_disabled_` variants with identical geometry.
- Buttons use eight-pixel horizontal and five-pixel vertical text padding. Keep label positions stable.

Save editable .aseprite files and exported PNG copies in `art/themes/<theme>/`.
Keep native-scale sample-text previews in `art/`, outside runtime resources.
Check readability of all states, including keyboard focus and disabled buttons.

Update PIXEL_ART.md with verified palettes, dimensions, slice insets, and padding.
Do not modify Java, settings behavior, or localization.
