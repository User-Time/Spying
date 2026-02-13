![Minecraft](https://img.shields.io/badge/Minecraft-1.21+-green)
![Platform](https://img.shields.io/badge/Platform-Paper-blue)

# Spying

A lightweight Paper staff invisibility plugin that simulates fake offline mode with hidden join/quit messages and a built-in status display.

## ✨ Features

- Toggle fake-offline mode with `/spying`
- Hide staff from player list (Tab)
- Suppress join/quit messages
- Built-in ActionBar status display while vanished
- Safe UUID-based player tracking
- Modern Paper Brigadier command system

## 📦 Requirements

- Paper 1.21+
- Java 21 (recommended for latest Paper versions)

> This plugin does NOT support Spigot or older Paper versions.

## 🚀 Installation

1. Download the latest release from the Releases page.
2. Place the `.jar` file into your server's `plugins/` folder.
3. Restart the server.

## 🔑 Permissions

| Permission      | Description                              | Default |
|----------------|------------------------------------------|---------|
| `spying.use`   | Allows the player to toggle spying mode | OP      |

## 🛠 Command

/spying


Toggles fake-offline invisibility mode.

## 📖 How It Works

When enabled:

- The player is hidden from other players.
- A fake quit message is broadcast.
- Join/quit messages are suppressed.
- An ActionBar indicator displays vanish status.

When disabled:

- The player becomes visible again.
- A fake join message is broadcast.

## 📜 License

This project is licensed under the MIT License.

You are free to use, modify, and distribute this software.
