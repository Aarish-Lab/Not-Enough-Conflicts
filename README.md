# Not Enough Conflicts

**Find every keybind. Resolve every conflict.**

- **Author:** Dark_Venice747
- **Mod ID:** `notenoughconflicts`
- **Minecraft:** 26.1.2
- **Loader:** Fabric Loader 0.20.1+
- **Java:** 25.0.1
- **Fabric API:** 0.155.3+26.1.2
- **Mod Menu:** 18.0.2 (optional at runtime)

## What this source now implements

- Adds a paginated, dynamically populated mod-tab strip to the **original Minecraft Controls screen**.
- Tabs are generated from registered vanilla `KeyMapping` entries plus supported Multi Key Bindings actions; Minecraft and detected mods with registered controls get their own tab. Not Enough Conflicts also has an explicit tab with a clear empty-state message until it exposes its own keybinding. An **All** tab preserves the original unfiltered view.
- Filters the vanilla keybinding list instead of drawing a replacement list. The native keybinding rows and their rebind controls remain responsible for editing and saving bindings.
- Adds a per-tab search field when Controlling is absent. When Controlling is detected, this project does not add a second search field; an optional adapter filters Controlling's existing entry source so its search remains usable.
- Retains the separate Universal Keybind Finder button and its keyboard/mouse capture, Exact Match / Contains Key modes, conflict highlighting, and adds Global / Selected Mod search scope.
- Detects Multi Key Bindings entries and modifier chords through an optional reflection adapter. Its existing native rows are retained in the Controls list; custom toggle actions are grouped under Multi Key Bindings.
- Keeps a provider SPI for keybinding systems that can explicitly publish their data to the Universal Finder.

## Important ownership and compatibility boundaries

Minecraft's public `Options.keyMappings` array is the baseline. Mod ownership is inferred from a registered mod's key-translation namespace; this is best-effort, not a universal ownership API. Mods that use another mod's namespace or keep private input systems need a provider integration.

The native tab filter preserves existing native list-entry objects, including Multi Key Bindings rows. Mod ownership is resolved from the action translation key; custom toggle actions owned by Multi Key Bindings appear in its own tab. Arbitrary provider-only inputs can be searched in the Universal Finder but are not synthesized into editable native rows. The mod does not disable or replace Controlling or Multi Key Bindings.

Candidate versions for a compatibility test on this target are:

- Controlling Fabric `26.1.2-26.1.2.7`
- Multi Key Bindings `1.4.1+26.1.2`

These versions are identified as supporting Minecraft 26.1.2, but **this project has not been runtime-tested with either mod**. Multi Key Bindings documents compatibility with Controlling, not with Not Enough Conflicts. See the test matrix in `docs/COMPATIBILITY.md`.

## Build on GitHub

1. Create a GitHub repository named `Not-Enough-Conflicts`.
2. Extract this ZIP and upload the **contents** of the `Not-Enough-Conflicts` folder to the repository root.
3. Push to `main` (or `master`).
4. Open **Actions → Build Not Enough Conflicts**.
5. When the workflow succeeds, download the `NotEnoughConflicts-26.1.2` artifact from that workflow run.

The workflow installs Temurin Java 25.0.1 and Gradle 9.3.1, runs `clean build`, and uploads the expected JAR. A successful CI build is still not proof of runtime compatibility.

## Build locally

Requires JDK 25 and internet access for Gradle / Minecraft / Fabric dependencies.

Windows PowerShell:

```powershell
.\gradlew.bat --no-daemon clean build
```

Linux / macOS:

```bash
chmod +x ./gradlew
./gradlew --no-daemon clean build
```

The compiled JAR is expected at `build/libs/NotEnoughConflicts-26.1.2.jar`.

## Current verification status

The source and project archive have been updated, but this environment has Java 21 rather than the required Java 25 and cannot reach dependency repositories. Therefore a clean Java 25 build, Minecraft client launch, screen-layout verification, and third-party compatibility run remain **not tested**. Do not treat this ZIP as a verified release JAR.
