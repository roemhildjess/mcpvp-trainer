PvP Training Mod - Minecraft 26.2 compatibility patch

Changes:
- Replaced removed GuiGraphics rendering overrides with GuiGraphicsExtractor/extractRenderState.
- Updated screen navigation to minecraft.gui.setScreen(...) and minecraft.gui.screen().
- Updated mouse click and scroll event signatures.
- Updated key mapping registration to Fabric KeyBindingHelper and Category.
- Replaced ResourceLocation with Identifier.
- Moved client-only keybind/tick setup out of the common ModInitializer.
- Added the missing List import and corrected detail-screen text wrapping.
- Kept the existing fabric.mod.json entrypoints intact.

Important:
The old PvpPackets classes are only packet data/codecs. They are NOT registered as
Fabric 26.2 CustomPacketPayload handlers. The "Üben" button therefore does not
start a real server-side training session yet. That networking feature needs a
separate migration and server/client payload registration.

Build status:
This archive has been source-patched, but a full Gradle build could not be run
in this environment. Run `gradle build --no-daemon` (or your GitHub Actions
workflow) and share the next build log if any API signature differs in your
exact Minecraft 26.2 mappings.


Build-Fix v2:
Fabric Loader und Fabric API werden jetzt mit modImplementation eingebunden,
damit Loom die Fabric-Mod-Abhängigkeiten auf dem Compile-Classpath bereitstellt.
Dies behebt den fehlenden KeyBindingHelper-Import, sofern die angegebene Fabric-API-Version
für Minecraft 26.2 das Keybinding-Modul enthält. Ein vollständiger CI-Build wurde hier
nicht ausgeführt.
