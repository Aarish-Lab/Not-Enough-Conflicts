# Build and test status

## Source implementation

- [x] Dynamic mod tab model based on registered vanilla key mappings.
- [x] Native Controls tab strip and existing-row filtering, preserving vanilla row widgets and rebind controls.
- [x] Per-tab search field when Controlling is absent.
- [x] Optional adapter for Controlling's existing search/list pipeline; no duplicate search field is added.
- [x] Optional Multi Key Bindings discovery for additional bindings and modifier chords.
- [x] Preserve the separate Universal Keybind Finder.
- [x] Add Global / Selected Mod scope to the Finder.
- [x] Add explicit compatibility and verification documentation.
- [x] Resource JSON and mixin-source reference checks.
- [x] Java parser-level syntax scan (full type resolution unavailable without dependencies).

## Not verified

- [ ] Clean build using Java 25.0.1.
- [ ] Minecraft 26.1.2 client launch.
- [ ] Visual/layout test at multiple resolutions and GUI scales.
- [ ] Controlling Fabric 26.1.2-26.1.2.7 runtime compatibility.
- [ ] Multi Key Bindings 1.4.1+26.1.2 runtime compatibility.
- [ ] Mod Menu 18.0.2 runtime test.
- [ ] Multi-binding and modifier preservation test.
- [ ] Large modpack performance and memory test.

## Environment limitation

The available runtime has OpenJDK 21, not the project's required Java 25.0.1. The Gradle wrapper build was attempted but could not download Gradle because `services.gradle.org` could not be resolved. Minecraft/Fabric dependencies are not cached. A `javac` parser-level scan found no syntax-parser errors, but type resolution could not run because Minecraft, Fabric, Mixin, LWJGL, Gson, and Mod Menu dependencies were unavailable. Consequently, no Java 25 build or game runtime test can be reported from this environment. The GitHub Actions workflow is configured to perform the actual build in CI.
