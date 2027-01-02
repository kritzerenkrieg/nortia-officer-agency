# Nortia Officer Agency

<img src="icon.png" width="96" alt="Agency emblem">

A [Starsector](https://fractalsoftworks.com/) mod for 0.98.5a. A walk-in office on Nortia (Askonia) finds officers to order.

- Choose the level, portrait, name, personality and skills. Skills you leave open are filled at random.
- The agency contacts you when the officer is ready. You then have 120 days to return and sign them on.
- Sigrid Krieger runs the office. Complete contracts to earn her trust, and she may tell you her story.

![The agency](graphics/illustrations/noa_agency.jpg)

## Install

Download the zip from [Releases](https://github.com/kritzerenkrieg/nortia-officer-agency/releases) and extract it into Starsector's `mods` folder, or add it with [TriOS](https://github.com/wispborne/TriOS).

No other mods are required. With Combat Chatter, officers can be given a voice, and Sigrid has her own. With LunaLib, you can change waiting times, prices and more in its settings menu.

## Removing the mod

The mod can be removed from a game in progress. If you have saved your own loadouts for the Sunder (Obst), delete them in the refit screen first, then save.

## Build

Put this folder in Starsector's `mods` folder, with Combat Chatter and LunaLib installed next to it (needed to compile, not to play).

- `./build.sh test` builds the jar and runs the checks. The script uses the Linux version of the game.
- `./release.sh` publishes the version in `mod_info.json`.

## License

[MIT](LICENSE), for the code, art and story.
