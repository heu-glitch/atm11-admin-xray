# ATM11 Admin X-ray (NeoForge source project)

This is a **server-authoritative admin ore scanner** for the current ATM11 line:
Minecraft 26.1.2 / NeoForge 26.1.2. It has a client hotkey and a small UI, while
permission checks and ore discovery are performed on the server.

## What it does

- `X`: toggle the scan on/off.
- `O`: open the settings UI.
- Radius can be set from 8 to 24 blocks.
- The server scans only already-loaded chunks around the player.
- The server sends a maximum of 96 nearest block positions per scan.
- Detection currently matches registered block IDs whose path contains `ore`,
  which includes vanilla and typical ATM11 ore block IDs.
- Only players with OP permission level 2 or higher may use it.
- Scan refresh interval: 40 server ticks (about 2 seconds).

## Important limitation

The included client display is a compact HUD/radar list with ore name, distance,
and coordinates. It does **not** make blocks transparent and does not yet draw
3D boxes through terrain. The scan itself is server-side and permission-checked.

## Build

Requirements:

- Java 25 (Minecraft 26.1.2 toolchain)
- Gradle 9.2.1 or newer
- Internet access for Gradle to resolve NeoForge and plugin dependencies

From this directory run:

```bash
gradle build
```

The mod jar will be written to `build/libs/`.

## Install

1. Back up the server and its world.
2. Install the resulting `atmadminxray-1.0.0.jar` in the server's `mods` folder.
3. Install the same jar in the `mods` folder of each client that should use the UI/hotkeys.
4. Restart the server and clients using the same ATM11 release.
5. Grant the intended admins OP level 2 or higher (`/op <player>`).
6. In game, press `X` to toggle or `O` to open the menu.

The server does not trust client-sent ore locations or permission claims. The client
only requests a toggle or radius change; the server decides whether the player is
allowed and performs every scan.

## Compatibility note

ATM11 has multiple released pack versions. This project targets Minecraft 26.1.2
and NeoForge 26.1.2.128; it is not intended for older ATM11 builds such as 1.21.1.
Use matching client/server pack versions. The source project should be compiled
against the exact NeoForge version used by your server before deployment.
