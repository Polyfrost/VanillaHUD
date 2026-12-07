# VanillaHUD

[![Modrinth downloads](https://img.shields.io/modrinth/dt/pWXJaKrX?style=flat&logo=modrinth&label=Modrinth&color=1bd96a)](https://modrinth.com/mod/vanillahud)
[![CurseForge downloads](https://img.shields.io/curseforge/dt/1147254?style=flat&logo=curseforge&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/vanillahud)

VanillaHUD turns the parts of Minecraft's own HUD into elements you can move, scale and hide. It covers the hotbar, action bar, held item tooltip, title, scoreboard, tab list and boss bar.

![HUD editor](.github/images/hud-editor.gif)

### Hotbar

Health, hunger, armor, air, mount health, the experience bar and the experience level are separate elements, each with its own position.

Neat features:
- Animate the selected slot highlight between slots!
- Turn off the health bar animation on damage and healing, and the hunger bar shake (replicates 1.7)
- Always show hardcore hearts!
- Hide the experience bar or the experience level
- Draw the locator bar's waypoints over the experience bar

![Hotbar animation](.github/images/hotbar.gif)

### Action bar

- Turn off the rainbow color that the "Now Playing" text uses when a jukebox starts

### Held item tooltip

- Keep the item name on screen all the time, or make it disappear without a fade

### Title and subtitle

- "Auto Scale" to shrink titles that go out of window bounds

### Scoreboard

- Hide the red score numbers (always, or only when they're just consecutive numbers)
- Hide the numbers when every line has the same score
- Change the color of the score numbers
- Hide the scoreboard title, or keep it on screen when there are no lines
- Custom background colors for the title and the body
- Use a PNG image as the scoreboard background
- Text shadow

![Scoreboard options](.github/images/scoreboard.gif)

### Tab list

- Animate the tab list opening and closing
- Hold or toggle mode for the tab key
- Limit how many players are shown
- Show ping as a colored number (you pick the color for each range)
- Hide the fake ping values some servers send
- Hide the header, the footer, the player heads or the ping
- Put yourself at the top of the list
- Custom background colors for the header, body, footer and player rows
- Turn off the text shadow

![Tab list](.github/images/tab-list.gif)

### Boss bar

- Hide the boss name or the health bar

### Status effects and closed captions

These two only exist on the Fabric versions.

- Move, scale or hide the status effect icons
- Move, scale or hide the closed captions
- Custom text color, background color and text shadow for the captions

## Supported versions

- Minecraft 1.8.9 on Ornithe.
- Minecraft 1.21.1, 1.21.11, 26.1-26.3, and 26.4-rc-2 on Fabric.

VanillaHUD needs [OneConfig](https://modrinth.com/mod/oneconfig) and Fabric Language Kotlin. The Fabric builds also need Fabric API.

## Support

- Report bugs and ask questions on the [Polyfrost Discord](https://polyfrost.org/discord).
- Check [Polyfrost Status](https://status.polyfrost.org/) if a Polyfrost service is down.
