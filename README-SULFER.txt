# Sulfer Client - 3D font + theme picker

This project uses the Mochi Boom Extrude DEMO TTF as its custom UI font and adds a top-right button that cycles Purple, Rose, Blue, Green and Gold themes. The selected theme is saved in `config/sulfer-client-theme.txt`.

## Important font licence note
The included font is marked personal-use only and may not be used commercially. Keep this repository private and use the built mod only for your own personal use. Do not publish or redistribute the font or a JAR containing it. For commercial/public distribution, obtain a suitable licence from the font author and replace the font asset.

## Build
The GitHub Actions workflow builds the Fabric mod on pushes to `main` and on manual dispatch.

Matte menu update:
- White replaces blue in the accent palette and is the default theme.
- Vanilla singleplayer, multiplayer and options screens receive a dark matte overlay.
- Existing vanilla controls and navigation are preserved.
