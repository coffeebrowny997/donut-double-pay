# Donut Double Pay

A small client-side Fabric mod for Minecraft 1.21.11 on DonutSMP.

When someone pays you money, the payment chat message becomes clickable. Clicking it fills your chat box with a `/pay` command that sends the same player double the amount. It does not press Enter for you.

Examples:

- `mospodaddy paid you $1.` suggests `/pay mospodaddy 2`
- `mospodaddy paid you $244k.` suggests `/pay mospodaddy 488k`
- `mospodaddy paid you $48m.` suggests `/pay mospodaddy 96m`
- `.Bedrock_User paid you $1k.` suggests `/pay .Bedrock_User 2k`

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.16.0 or newer
- Java 21

Fabric API is not required.

## Install

Download the jar from the GitHub release and put it in your Minecraft `mods` folder.

Make sure old versions of this mod are removed before launching.

## Build

```powershell
.\gradlew.bat --no-daemon clean build
```

The built jar will be in `build/libs/`.
