# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed

- Fixed the item name sometimes moving up or down by itself
- Fixed the item name and action bar staying behind extra heart rows once their place in Edit HUD had been changed. Text you put where the rows reach now goes above them too
- Fixed the scoreboard sometimes not staying where you moved it
- Fixed hearts, armor, and hunger staying out of place after the number of heart rows changed
- Fixed the old item name jumping sideways for a frame when you switch items

## [3.5.28] - 2027-01-01

### Changed

- Requires OneConfig 1.13.0 and PolyCompose 3.2.2
- HUD drawing allocates less
- Less CPU work each frame for the scoreboard, tab list, and other HUD text
- The tab list preview in Edit HUD is no longer collapsed and shows up to 5 players

### Fixed

- Fixed Poppins text sitting one pixel too low
- Fixed the tab list's square corners, hearts behind the background, and box showing before the names on 1.8.9
- Fixed the tab list jumping sideways when it opens with scores or player badges
- Fixed long names in the tab list being cut too short or running into the next column
- Fixed other mods' features disappearing with a hidden HUD, such as Simple Voice Chat's icons with the status effects on 1.21.1
- Fixed VanillaHUD being turned off when Edit HUD is opened outside a world with mods that add their own HUD, such as clientcommands
- Fixed errors flooding the log while the F3 profiler chart is open and the air bar is hidden on 1.21.1
- Fixed hearts, armor, hunger, air, experience, and the item name leaving the screen when the hotbar is docked to the top, left, or right. They now stay in their usual place at the bottom
- Fixed the Side option of the experience and status bars not moving them to that side of the screen
- Fixed item counts missing from the hotbar with text shadow off and Polydium installed
- Fixed some server name tags showing only their background with Polydium installed
- Fixed words changed by SkyHanni's Visual Words switching back to the originals with Polydium installed
- Fixed the tab list being empty on 1.8.9 with the player list key set to a mouse button
- Fixed the tab list background sometimes ending one pixel short on the right
- Fixed hidden HUDs not showing when their visibility key is pressed
- Fixed text in custom server fonts staying on screen when its HUD is hidden by a key

## [3.5.27] - 2026-12-24

### Changed

- Less CPU work each frame for HUDs that have nothing to show
- The hotbar's Text > Size now only scales the stack counts. Use Scale or the corner handles to resize the whole hotbar
- The item name and action bar now move up when extra heart rows would cover them
- Words changed by SkyHanni's Visual Words now show in the tab list and scoreboard

### Fixed

- Fixed fading white titles and subtitles flashing for one frame
- Fixed the tab list running off both sides of the screen with "Don't Squash Long Names" on; the whole list is now drawn smaller to fit
- Fixed HUD text in server resource pack fonts being misplaced with a text case, bold or Poppins selected
- Fixed tab list names being cut off when the tab list is scaled down
- Fixed the tab list jumping to another height in game after being dropped in the middle of the screen
- Fixed the hotbar and held item previews being empty in Edit HUD while in spectator mode
- Fixed HUDs flickering with Gnetum when opening or closing the inventory

## [3.5.26] - 2026-12-23

### Changed

- Listed Minecraft 26.4.1 as supported on Modrinth and CurseForge
- HUD previews now show in Edit HUD when it is opened without a world, like from the title screen
- The experience level now keeps the resource pack color set through Cera on 1.8.9

### Fixed

- Fixed the hotbar showing the old item count after eating on 1.8.9
- Fixed the tab list ignoring its text shadow setting on 1.8.9

## [3.5.25] - 2026-12-14

### Changed

- Chat draws over the hotbar, health, armor, hunger, air, experience, held item tooltip, action bar, title, boss bar, scoreboard and status effect HUDs again, like in vanilla
- Requires OneConfig 1.11.3 and PolyCompose 3.1.7

## [3.5.24] - 2026-12-13

### Changed

- Player heads in tab list header and footer lines now keep the tab list's clipping, fade and background
- The tab list preview in Edit HUD is collapsed so it no longer covers other HUDs
- Cloning or exporting the Default profile now keeps the HUD layout
- Needs OneConfig 1.11.2 and PolyCompose 3.1.5

### Fixed

- Fixed the hotbar, hearts, food and experience bar disappearing with Exordium unless a screen was open
- Fixed the vanilla hotbar staying on screen with Gnetum when a mod such as Steamify replaces the hotbar
- Fixed old food icons staying under mount hearts with Gnetum
- Fixed SmoothHud not moving the hotbar selection when VanillaHUD's animation is off
- Fixed server resource pack fonts in the tab list and scoreboard looking dark
- Fixed the title shifting for one frame when it changes
- Fixed HUD sprites drawing one pixel off at some positions
- Fixed the 1.8.9 boss bar title being cut off at the top, and boss bar jitter on 1.8.9
- Fixed HUD previews overflowing their tiles in the HUD picker
- Fixed a crash when another mod draws null text

## [3.5.23] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2 and PolyCompose 3.1.5

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

### Fixed

- Fixed zero-width HUDs jumping around in Edit HUD

## [3.5.22] - 2026-12-02

### Changed

- Animated resource pack HUD sprites (hearts, food, experience bar, hotbar selector) now animate
- Title, subtitle, tab list, closed captions, held item tooltip and action bar previews only show in Edit HUD, not behind the config menu
- Needs OneConfig 1.10.3 and PolyCompose 3.1.2

### Fixed

- Fixed animated items freezing in the hotbar with Polydium, and blurry item icons on scaled HUDs
- Fixed dark lines between rounded scoreboard rows
- Fixed Detail Armor Bar ignoring the armor HUD's position

## [3.5.21] - 2026-11-29

### Changed

- Needs OneConfig 1.9.3 and PolyCompose 3.0.7

### Fixed

- Fixed hearts and hunger staying blank after a HUD profile reload until the OneConfig menu was opened
- Fixed the tab list being off-centre with mods that scale it, such as Noxesium
- Fixed the tab list being too narrow for names changed by other mods, such as TierTagger

## [3.5.20] - 2026-11-25

### Changed

- Needs OneConfig 1.9.3 and PolyCompose 3.0.7

### Fixed

- Fixed status effect timer mods (Effect Timer Plus, Status Effect Bars) drawing at the old debuff row spot. They now follow the moved row

## [3.5.19] - 2026-11-25

### Changed

- Needs OneConfig 1.9.3 and PolyCompose 3.0.7

### Fixed

- Fixed health, armor, hunger, air and experience bars stuck in the wrong spot. Bars not anchored to another HUD go back to their default position once

## [3.5.18] - 2026-11-24

### Changed

- Tab list heads are faster to draw. Each player's head is one cached image, so an open tab list no longer redoes skin work every frame
- "Better Hat Layer" is renamed to "Show 3D Heads" to match Chatting
- Text widths on 1.8.9 now match the font PolyCompose draws with
- Needs OneConfig 1.9.3 and PolyCompose 3.0.7

### Fixed

- Fixed thin lines between scoreboard rows on 1.8.9
- Fixed newly added HUDs being placed as if they were a default-sized box
- Fixed HUD backgrounds getting soft edges or light seams at fractional GUI scales

## [3.5.17] - 2026-11-23

### Fixed

- Fixed the tab list being sized for more players than it shows
- Fixed the air bubbles and mount hearts not moving with their HUDs on 1.8.9 (#200, #201)
- Fixed the locator bar's markers flickering or disappearing with Gnetum (#195)

## [3.5.16] - 2026-11-23

### Changed

- The experience level colour now follows Polytone resource packs (#196)
- Needs OneConfig 1.9.3 and PolyCompose 3.0.5

### Fixed

- Fixed the status bars shifting out of place when Noxesium scales the hotbar
- Fixed the locator bar overlay being covered by the experience bar with Gnetum (#195)

## [3.5.15] - 2026-11-23

### Changed

- More performance improvements: style settings, HUD positions and font widths are cached across frames, and on 1.21.11 and newer HUD items are drawn by the game's own item renderer
- Needs OneConfig 1.9.3 and PolyCompose 3.0.5

### Fixed

- Fixed the boss bar drawing over the tab list on 1.8.9

## [3.5.14] - 2026-11-22

### Changed

- Large performance improvements, most of all on 1.8.9: HUDs are only redrawn when what they show changes, and text, icons and the scoreboard do far less work each frame

### Fixed

- Fixed the hotbar drawing in a different order than vanilla, which broke mods that draw on top of it
- Fixed status bars staying on screen after a gamemode switch with Gnetum installed (#192)
- Fixed HUD sprites not loading from protected server resource packs

## [3.5.13] - 2026-11-22

### Fixed

- Fixed HUD elements that should be hidden staying on screen after closing the mod menu with Gnetum installed (#180)

## [3.5.12] - 2026-11-22

### Changed

- The hotbar, status bars and experience bar now move together as one group by default, and so do the title and subtitle (#161)
- Needs OneConfig 1.9.1 and PolyCompose 3.0.2

### Fixed

- Fixed hotbar items disappearing during the pickup animation
- Fixed hotbar items being rendered again and again during the pickup animation, which also keeps them sharp
- Fixed the hotbar text shadow setting being lost when moving over old configs
- Fixed HUD textures not updating after a resource pack reload on 1.8.9

## [3.5.11] - 2026-11-21

### Added

- Added background image scaling modes to the scoreboard
- Added support for SoundFix closed captions (#164)
- Added `VanillaHudApi`, which lets other mods have an element drawn exactly as vanilla draws it

### Changed

- Updated to OneConfig 1.9.0, which needs PolyCompose installed
- The health, hunger, armor and air bars and the experience bar are now separate HUDs you can move on their own
- Mount health shows in place of the hunger bar, like in vanilla. The separate Mount Health HUD is gone
- The held item name sits above the hotbar and moves with it
- The level number follows the text options
- The HUD editor previews HUDs with sample data, and only uses sample data for HUDs with nothing to show
- Performance improvements for the hotbar, scoreboard, boss bar and item names

### Fixed

- Fixed scaled titles spilling out of their box
- Fixed status bars not lining up with the rows the game stacks or with the element below them (#156)
- Fixed HUD text and icons sitting off the pixel grid or off their box
- Fixed § colours being lost in HUD text
- Fixed HUDs drawing over each other with Gnetum
- Fixed the item pickup animation
- Fixed the experience level text shadow
- Fixed the held item tooltip overlapping other elements
- Fixed the hotbar reversing its slot order when placed on its top side
- Fixed old configs not moving over before the HUDs load (#155)

## [3.5.10] - 2026-10-24

### Changed

- Improved performance

### Fixed

- Fixed the tab list being off-center sometimes
- Aligned effect rows to the element's side and removed the empty row gap (#147)

## [3.5.9] - 2026-10-07

### Fixed

- HUD state is properly restored after the preview
- Fixed rotated hotbar icons not working on 1.8.9 when paired with Argentum (#136)

## [3.5.8] - 2026-10-06

### Fixed

- Fixed a crash in the tab list preview when player profiles could not be fetched

## [3.5.7] - 2026-10-05

### Added

- Added an experience bar toggle
- Added an experience level toggle
- Added a locator overlay toggle
- Added the mod icon to the mod metadata

### Fixed

- The correct title is now restored after the preview
- Fixed scoreboard settings like player heads and small ping
- Fixed the boss bar health toggle

## [3.5.6] - 2026-10-03

### Fixed

- Fixed more scaling issues, such as the 1.8.9 scoreboard title sitting too high with Argentum (#121)

## [3.5.5] - 2026-10-03

### Changed

- Improved performance on 1.8.9

### Fixed

- Fixed scaling issues
- Fixed the tab animation
- Fixed Better Hat Layer with Argentum on 1.8.9

## [3.5.4] - 2026-10-02

### Fixed

- Fixed scoreboard and tab list options on 1.8.9

## [3.5.3] - 2026-10-02

### Added

- Added support for Minecraft 1.8.9

### Changed

- Improved hotbar performance

## [3.5.2] - 2026-10-02

### Changed

- Improved performance by caching HUD sizes and only re-measuring the scoreboard, boss bar, action bar, tab list, title, subtitles and held item name when their content changes, instead of every frame

## [3.5.1] - 2026-09-29

### Changed

- Improved performance by no longer measuring the tab list and title HUDs while they aren't showing

## [3.5.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

### Fixed

- Fixed the footer cache check (performance improvement)
- Fixed Closed Captions config migration when updating from older versions
- Fixed some HUD rendering glitches
- Attempted to fix HUD positioning issues

## [3.4.9] - 2026-08-28

### Fixed

- Fixed the scoreboard still being visible at 0% opacity

## [3.4.8] - 2026-08-23

### Fixed

- Fixed default positions with OneConfig 1.1.10

## [3.4.7] - 2026-08-18

### Fixed

- Fixed caching issues with the tab list

## [3.4.6] - 2026-08-15

### Changed

- The hotbar, status bars and experience bar were merged into one HUD element

### Fixed

- Fixed older configs not migrating properly (#108)

## [3.4.5] - 2026-08-10

### Added

- Added SkyCubed and SkyHanni compatibility for the Tab List HUD animation (#105)

### Changed

- Renamed Text Type to Text Shadow (#109)

### Fixed

- Fixed tab list ping not being properly centered (#103)

## [3.4.4] - 2026-07-30

### Fixed

- Reset leftover HUD positions from older versions
- Unlocking one HUD no longer freezes every other HUD in place
- Fixed HUD positions breaking when the window is resized in the editor

## [3.4.3] - 2026-07-30

### Fixed

- Fixed HUD positions

## [3.4.2] - 2026-07-29

### Fixed

- Fixed the example HUD position

## [3.4.1] - 2026-07-29

### Changed

- Updated to support OneConfig 1.0.12

## [3.4.0] - 2026-07-28

### Added

- Added a Text Type option (shadow / no shadow) to Closed Captioning (#96)
- Added "Keep Background Color" to the scoreboard background image, which keeps the background enabled (#100)

### Changed

- Renamed the Subtitles HUD to Closed Captioning. Existing settings and positions are carried over automatically
- The scoreboard background image uses OneConfig's file browser
- Improved performance

### Fixed

- Fixed scaled HUDs drifting off their vanilla anchor (#97)
- Fixed locked HUDs losing their vanilla anchoring after a GUI scale or resolution change (#99)
- Fixed live captions being mixed into the preview while editing the Closed Captioning HUD (#98)

## [3.3.0] - 2026-07-26

### Removed

- Removed compatibility with Skyblock Custom Scoreboard, which added unintended behavior

## [3.2.2] - 2026-07-26

### Fixed

- The Custom Scoreboard HUD is no longer locked by default

## [3.2.1] - 2026-07-26

### Added

- Added config migrations

## [3.2.0] - 2026-07-23

### Added

- Added support for locking HUDs

## [3.1.2] - 2026-07-20

### Fixed

- Fixed GUI positions messing up after changing GUI scale (#93)
- Fixed the player list being measured incorrectly in the HUD editor
- Fixed locator bar elements not moving with the experience bar (#92)

## [3.1.1] - 2026-07-19

### Fixed

- Fixed a crash on 1.21.8–1.21.11

## [3.1.0] - 2026-07-19

### Added

- Added hardcore hearts customization, which lets you set your hearts to always hardcore or always normal (#84)

### Fixed

- Fixed a major bug related to the way configs were stored
- Fixed "Show self at top" not working with low player limits (#88)
- Fixed numerical ping overlapping names on large GUI scales (#87)

## [3.0.2] - 2026-07-17

### Fixed

- Fixed the default position in certain cases

## [3.0.1] - 2026-07-17

### Fixed

- OneConfig and Fabric API are now properly marked as dependencies

## [3.0.0] - 2026-07-16

### Added

- Added the status effects and closed captions HUDs
- Added a custom scoreboard background image (#29)
- Added basic compatibility with Skyblock Custom Scoreboard

### Changed

- The same mod you know and love, now for Fabric on Minecraft 1.21.1 and newer
- Now built around OneConfig v1

## [2.2.12] - 2025-04-27

### Fixed

- Fixed a crash caused by a SkyHanni change

## [2.2.11] - 2025-04-10

### Fixed

- Fixed compatibility with SkyHanni beta
- Fixed text render issues with the SkyHanni compact tab

## [2.2.10] - 2024-08-07

### Added

- Added compatibility with the OverflowAnimations 1.7 tab list

## [2.2.9] - 2024-07-24

### Removed

- Removed Patcher tab shifting support

### Fixed

- Integrated tab features into SBA and SkyHanni instead of letting them overwrite VanillaHUD
- Fixed more tab compatibility with mods (e.g. MegaWallsEnhancements, Essential)
- Fixed some Forge events not being posted properly
- Fixed scoreboard Y padding
- Fixed tab padding by 1 pixel

## [2.2.8] - 2024-06-27

### Changed

- Updated the Gradle wrapper

### Fixed

- Fixed old SkyHanni versions failing regardless of our detection

## [2.2.7] - 2024-06-25

### Added

- Added SkyHanni custom scoreboard support

### Fixed

- Fixed Forge events not being called after a cancel
- Fixed compatibility with old versions of SkyHanni

## [2.2.6] - 2024-06-24

### Fixed

- Fixed HUDs not showing in debug by default
- Fixed the tab list with SkyHanni Compact Tab
- Fixed the icon

## [2.2.5] - 2024-06-24

### Changed

- Set "Show Self At Top" for the tab list to off by default

## [2.2.4] - 2024-06-24

### Added

- Added a Better Hat Layer feature for the tab list
- Added migration for old Patcher settings

### Changed

- Increased the default Y position of the tab list to make room for the boss bar
- Relicensed to GPL 3.0 with a Minecraft exception

### Fixed

- Fixed the tab list width and height being delayed by a frame
- Fixed the scoreboard not cancelling with ChatTriggers
- Fixed title opacity not applying properly
- Fixed the example state not applying to background opacity
- Fixed tab list conflicts with Hytils Reborn

## [2.2.3] - 2024-05-09

### Changed

- Improved the FPS of tab list rendering

### Fixed

- Fixed more hotbar-related bugs
- Fixed the tab list with the Edit HUD screen

## [2.2.2] - 2024-05-06

### Fixed

- Fixed tab entry width going over the screen
- Fixed hotbar items not rendering with Apec

## [2.2.1] - 2024-05-06

### Fixed

- Fixed mods that use hotbar-related Forge events

## [2.2.0] - 2024-05-05

### Added

- Added hotbar customization, including repositioning any part of the hotbar (including health and hunger status) and making the hotbar vertical instead of horizontal
- Added tab list customization, essentially a port of the Tabulous mod, with new tab animations, toggle or key-press display, text shadow, ping text and colour, and more
- Added scrollable tooltips, which are significantly smoother than Sk1er's equivalent and can start at the top instead of in the middle
- Added Smart Score for the scoreboard, which keeps the score numbers if they are not consecutive, since some servers use them for legitimate purposes

### Changed

- Reorganized all HUDs into a single VanillaHUD mod, so they show under the VanillaHUD name in OneConfig instead of as individual mods

### Fixed

- Fixed the boss bar text position overlapping
- Fixed spectator text in held item tooltips not showing

## [2.1.1] - 2023-12-24

### Added

- Added Smooth Health in Bossbar

### Changed

- Renamed Item Tooltip to Held Item Tooltip

### Fixed

- Fixed held item tooltip compatibility with Apec (#9)

## [2.1.0] - 2023-12-12

### Added

- Added item tooltip customization

### Fixed

- Fixed the boss bar text position not respecting scale

## [2.0.1] - 2023-11-25

### Fixed

- Fixed compatibility with Apec

## [2.0.0] - 2023-04-07

### Added

- Added OneConfig, a free and open-source configuration library with an elegant user interface. Press `R-SHIFT` to access any mod that uses OneConfig or supports it
- Added a Bar Position slider option
- Added a toggle for the scoreboard title
- Added a persistent scoreboard title
- Added a color option for score points
- Added title and subtitle customization

### Changed

- All HUD mods use the OneConfig HUD editor and its extra HUD features

### Removed

- Removed OneCore and Essential

## [1.1.1] - 2022-03-05

### Fixed

- Fixed GL translation and scaling

## [1.1.0] - 2022-03-05

### Changed

- Replaced W-CORE with OneCore

## [1.0.0] - 2022-02-19

### Added

- Initial release
