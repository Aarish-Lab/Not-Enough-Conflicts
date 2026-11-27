# Feature specification and acceptance criteria

## 1. Preserve the existing project

Modify the existing Not Enough Conflicts codebase. Do not replace working code unnecessarily, remove the Universal Keybind Finder, discard settings, or reset other mods' keybindings. Preserve the project identity, package namespace, metadata, license, and GitHub build workflow.

## 2. Native mod-based Controls tabs

Integrate tabs directly into Minecraft's existing Controls interface. Keep vanilla Controls functionality and appearance. Provide dynamically generated tabs for each mod that owns discoverable registered keybindings, including Minecraft. Do not hardcode a supported-mod list. Avoid tabs for mods with no discovered bindings unless there is a deliberate, clearly explained reason.

Each tab must display:
- Mod display name.
- All discovered keybindings for that mod.
- Full action descriptions.
- Current keyboard or mouse assignment.
- Search scoped to that mod.
- Existing native rebind/edit controls wherever possible.
- Live updates when bindings change.

Use horizontal scrolling or another responsive navigation pattern for many tabs. Preserve vanilla layout, UI scale, and keyboard navigation.

## 3. Discovery and ownership

Use the public Minecraft key-mapping registry as the baseline. Use reliable mod metadata or documented integration APIs to resolve ownership. A translation-key namespace can be a hint, but must not be treated as universally authoritative. Deduplicate by stable key-mapping identity, not by visible label alone. Handle late registrations and changes without scanning on every frame.

Expose a documented provider SPI for third-party systems. Providers must identify the owning mod, stable action identity, full description, current binding(s), and—where supported—a safe way to delegate rebinding. Do not mutate another mod's private state.

## 4. Third-party compatibility

Investigate exact versions and supported integration points for Controlling and Multi Key Binds before implementing adapters. Do not disable them, replace their screens, or assume they use vanilla rendering. Use isolated optional adapters and safe runtime detection. Avoid hard dependencies unless necessary and justified. Handle load order and mixin application safely. If an integration cannot be supported, retain the vanilla-compatible fallback and document the limitation.

## 5. Unified Universal Keybind Finder

Keep the existing separate Controls search icon. The finder must:
- Capture keyboard input, mouse buttons, and modifiers.
- Support combinations such as CTRL+R.
- Consume captured input so it does not trigger gameplay or UI actions.
- Support Exact Match and Contains Key.
- Search globally across all mods or only within the selected mod.
- Show mod, action description, binding, and conflict indication.
- Detect duplicate assignments without changing them.
- Preserve provider-published multi-bind values and avoid duplicate rows.

A captured modifier combination should not falsely match a simple single-key binding unless the matching semantics explicitly define that behavior.

## 6. Visual and interaction quality

Dark, restrained Not Enough Conflicts styling; native Minecraft integration; clean spacing; clear selected state; subtle conflict highlighting; responsive layouts; no duplicate search bars; no awkward overlay; no unnecessary separate window. Ensure tab navigation and rebind controls remain accessible at small resolutions and large UI scales.

## 7. Configuration

Persist settings, including existing finder preferences and any new tab/search preferences. Do not reset the user's settings during upgrades. Provide safe defaults and handle malformed or older config files gracefully.

## 8. Regression and release gates

Do not mark the feature complete until all three passes have actual evidence.

### Pass 1 — Functionality
- Dynamic tab discovery and correct ownership.
- Minecraft tab.
- No duplicate entries.
- Tab navigation and per-tab filtering.
- Global finder search across all tabs.
- Keyboard, mouse, and modifier capture.
- Exact and Contains modes.
- Conflict highlighting.
- Rebinding and persistence.

### Pass 2 — Compatibility
- Controlling exact version.
- Multi Key Binds exact version.
- Mod Menu exact version.
- Fabric API target version.
- Other tested Controls mods.
- Load-order / mixin interaction checks.
- Graceful fallback behavior.

### Pass 3 — Build and stability
- Java 25.0.1.
- Minecraft 26.1.2.
- Fabric Loader 0.20.1.
- Fabric API 0.155.3+26.1.2.
- Mod Menu 18.0.2.
- Clean Gradle build.
- Client launch and log review.
- Config migration/persistence.
- Different resolutions and UI scales.
- Large mod collections and performance/memory review.

A successful compilation is not proof of runtime compatibility. A workflow artifact is not proof that third-party integrations work. Report each test as passed, failed, or not tested, with versions and evidence.

---

## Implementation update (source package revision)

The current source now contains a first implementation of the native tab architecture:

- `KeybindsScreenMixin` adds a paginated tab strip to the existing Controls screen.
- `KeybindsScreenMixin` adds a paginated tab strip to the existing Controls screen.
- `AbstractSelectionListAccessor` exposes the existing list entries; the implementation filters those entry objects instead of rebuilding vanilla rows. This is intended to preserve native rebinding controls and Multi Key Bindings custom rows.
- `KeybindDiscovery` builds tabs from registered vanilla mappings and supported Multi Key Bindings actions. Ownership is inferred from action translation namespaces.
- A tab-scoped search box is added only when Controlling is absent. When Controlling is present, an optional adapter filters its existing `NewKeyBindsScreen.filterKeys(String)` entry source so its search field is reused.
- Multi Key Bindings additional entries and left/right modifier chords are discovered through optional reflection; no hard dependency is added.
- The Universal Finder has Global / Selected Mod scope and includes Multi Key Bindings bindings.

This is a source implementation, not a verified release. Namespace-based ownership is best-effort; provider-only inputs are available in the Universal Finder but are not synthesized into editable native rows. Controlling and Multi Key Bindings adapters are based on their published source APIs but have not been runtime-tested together. See `docs/COMPATIBILITY.md` and `BUILD_STATUS.md` for the exact untested gates.
