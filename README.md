# Nekoro Dark Mode Colors

Nekoro Dark Mode in colors you pick in the game. Client only.

The Color button in the Resource Packs screen opens a color screen: ready themes (gray and the colors of the
Nekoro Dark Mode resource pack), seven colors to change one by one (outline, frame, background, fill, accent,
light and text) with a color picker and hex fields, a live preview, a whole theme from one color, a random theme,
the colors in reverse order, codes to share your colors, and five slots for your own themes. The mod recolors the
textures in memory; textures reload only when the colors change.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/nekoro-dmc)

## Versions

| Minecraft | Loaders |
|---|---|
| 1.21.1 | NeoForge, Fabric |

## Config

`config/Nekoro/DarkModeColors/colors.json`: the chosen colors and the saved themes. A share code looks like
`NDMC:000000.160a1f.231338.331c51.9951ca.c7a4eb.c7a4eb` (outline, frame, background, fill, accent, light, text).

## Building

`source/build-all.ps1` builds both loaders into `release/<number>`. It first copies the Purple build of the
Nekoro Dark Mode resource pack to `source/common/resources/nekorodarkmodecolors/base.zip`, the textures every
color is made from.

## License

Code: MIT. The textures in `base.zip` are the Nekoro Dark Mode resource pack (CC BY 4.0, Alolan Xardas);
textures based on Minecraft belong to Mojang Studios, textures based on other mods belong to their authors.
