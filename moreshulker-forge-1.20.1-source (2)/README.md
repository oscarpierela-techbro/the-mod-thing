# More Shulker - Forge 1.20.1 (source; not yet compiled)

## Build
Option A (GitHub): upload the contents of this folder, including .github, to a new repository.
Open Actions, wait for "build", and download the moreshulker artifact.

Option B (PC): install JDK 17 and Gradle 8.8, then run `gradle build` here.
The jar is in build/libs/. `gradle runClient` starts a test game.

## Differences from the Bedrock add-on
- Real block entities replace the helper entities and script.
- Shulker boxes are refused by the slots, instead of being ejected with a sound.
- Upgrade recipes keep the box contents and custom name.
- Hoppers work with the boxes.
- Player inventory cells were added to the GUI textures.

## Test checklist
Place/open/close each tier; break filled boxes in survival and creative; upgrade a filled box;
try inserting a shulker box; rejoin a world; check two players on a server.
