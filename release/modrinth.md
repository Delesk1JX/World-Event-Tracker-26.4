# Wynncraft World Event Tracker — Unofficial Port

Unofficial Fabric port of **World Event Tracker** to **Minecraft 26.4 and 26.4.1** (Java 25, client-side only).

One jar works on both Minecraft **26.4** and **26.4.1**.

## Features

- Tracks Wynncraft world events and shows a chat notification when a tracked event is about to start.
- Click event notifications in chat to place a marker (same behaviour as the original mod).
- Copy chat messages while the chat screen is open:
  - **Ctrl + click** — plain text
  - **Alt + click** — text with Wynncraft-style colour/format codes
  - **Shift + click** — raw component representation
- Commands:
  - `/wet help` — command list
  - `/wet credits` — original authors and port information
  - `/wet list` — list tracked events
  - `/wet track <event>` / `/wet untrack <event>` — manage tracked events
  - `/wet track all` / `/wet untrack all`
  - `/wet toggle sound` — toggle notification sounds
  - `/wet reconnect` — reconnect to the community event bridge
- Optional community event bridge: receives and relays Wynncraft event announcements from other players so you can get notified even when you are not in the right world.
- Removed the upstream auto-update check, which compared this port against the original mod and falsely reported it as outdated.

## Requirements

- Minecraft **26.4** or **26.4.1**
- Fabric Loader **0.20.1 or newer**
- Fabric API (26.4.x build)
- Java **25**
- Client-side only (do not install on a server)

## Installation

1. Install Fabric Loader 0.20.1+ for Minecraft 26.4 / 26.4.1 and put Fabric API in your `mods` folder.
2. Put `World_Event_Tracker_Unofficial_Port-2.1.1+26.4.jar` in your `mods` folder.
3. Launch the game. A config file is created at `config/WET/tracked.json`.

## About the event bridge (backend)

The mod can connect to a community-run Socket.IO relay server (`https://we-server-c7yu.onrender.com/`) when you are in a Wynncraft world.

- **What it sends:** only event information parsed from Wynncraft chat (for example, the world event name and remaining time), plus your Minecraft username and mod version as connection metadata.
- **What it receives:** event notifications parsed by other connected players and relayed by the server, so you can be notified about events happening anywhere on Wynncraft.
- **What it does not send:** passwords, tokens, or Minecraft account credentials.
- If the bridge is unavailable or you are in the Wynncraft hub, local tracking and clickable chat messages still work; only cross-player event notifications are unavailable. Use `/wet reconnect` to retry.

## Credits and license

- Original **World Event Tracker** (listed on Modrinth as **Wynncraft World Event Tracker**) by **Samuelblue123** and **JustCactus**:
  - Modrinth: https://modrinth.com/mod/world-event-tracker
  - GitHub: https://github.com/Samuelblue123/World-Event-Tracker
- The original project credits **Pixlze** and the **Guild API** mod (https://modrinth.com/mod/guild-api) for code that supported its functionality.
- Unofficial port to Minecraft 26.4 / 26.4.1 maintained by **Delesk1JX**.
- Licensed under **LGPL-2.1-only** (same as the original project). See `LICENSE` and `NOTICE` in the source repository.
- Source, issues and changelog: https://github.com/Delesk1JX/World-Event-Tracker-26.4

This is an unofficial port and is not affiliated with Wynncraft, Mojang Studios, or Microsoft.
