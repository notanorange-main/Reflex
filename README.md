# Reflex

Reflex is an open source 1.8.8 EaglercraftX client, written by real humans with no AI.

The code is heavily commented so you can read it and learn how a client works, from startup to modules to the ClickGUI.

Built on [EaglercraftX](https://github.com/lax1dude/eaglercraft-1.8) by lax1dude (alt since its down: [EaglercraftX 1.8 Workspace](https://github.com/Eaglercraft-Archive/EaglercraftX-1_8-workspace)). Not affiliated with Mojang or Microsoft.

Keep in mind this is NOT the same code as Reflex NextGen

## Status

Early dev. Version `0.0.1-beta`. Expect things to be missing or broken.


## Bulding
```powershell
.\gradlew.bat generateJavaScript
.\gradlew.bat makeOfflineDownload
```

The offline HTML file ends up in `javascript/` and runs in any modernish browser.

## Adding a module

Modules are not implemented yet. This section will explain how once the module system exists.

## Contributing

Issues and pull requests are welcome. Keep code readable and comment why something is done, not just what it does.

## License

MIT. See `LICENSE`.

EaglercraftX and Minecraft code in the workspace keep their own licenses and are not covered by this one.
