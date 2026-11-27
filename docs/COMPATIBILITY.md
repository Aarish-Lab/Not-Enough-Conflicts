# Compatibility test matrix

Target environment: Minecraft 26.1.2, Fabric Loader 0.20.1, Java 25.0.1, Fabric API 0.155.3+26.1.2, Mod Menu 18.0.2.

| Component | Candidate version | Current status | Required verification |
|---|---|---|---|
| Vanilla Controls | Minecraft 26.1.2 | Source implementation only | Tabs, scroll area, rebinding, reset, UI scales |
| Controlling (Fabric) | 26.1.2-26.1.2.7 | Not tested | Search field remains unique; search and mod filtering compose; no mixin conflict |
| Multi Key Bindings | 1.4.1+26.1.2 | Not tested | Extra assignments and modifiers remain visible/editable; no duplicate rows |
| Mod Menu | 18.0.2 | Not tested | Config screen opens and closes correctly |
| Other Controls mods | Exact versions required | Not tested | Mixins, list mutations, category rows, and input handling |

## Compatibility notes

- Controlling adds a search field and conflict-focused controls to the keybindings screen. Not Enough Conflicts suppresses its own extra search field when the `controlling` mod ID is loaded, avoiding an intentional duplicate search UI. This does not prove the two mods' list mixins compose correctly.
- Multi Key Bindings adds multiple assignments and modifier support. Its published description says it is compatible with Controlling from version 1.1.0 onward. That statement is not evidence of compatibility with this mod.
- Vanilla Controls tabs filter the existing `AbstractSelectionList.children` entry objects after the native list is built. This preserves native row widgets and Multi Key Bindings custom rows rather than rebuilding or replacing them.
- Controlling uses a dedicated optional mixin adapter against its `NewKeyBindsScreen.filterKeys(String)` pipeline. The adapter returns filtered entries to Controlling's own search and list logic; it does not replace Controlling's screen or search box.
- Multi Key Bindings rows are identified through their public `getMultiKeyBinding()` / action data. Modifier chords are read from its `ModifierManager` when present. Custom toggle actions are grouped under the Multi Key Bindings tab.
- These adapters are based on the published source APIs, but have not been runtime-tested together. Changes in either mod's internal list APIs or mixin ordering may require an adapter update.
- Provider-only custom inputs can be displayed in the Universal Finder when a provider registers them. Editable provider rows are not synthesized into the native Controls tab list.

## Required test procedure

1. Launch the target environment with Not Enough Conflicts alone. Confirm All, Minecraft, and dynamically discovered mod tabs. Rebind one key in each tab, leave Controls, reopen, and verify persistence.
2. Install Controlling `26.1.2-26.1.2.7`. Confirm there is one search field, type a query, switch tabs, and confirm the search remains scoped to the selected tab.
3. Install Multi Key Bindings `1.4.1+26.1.2` alongside Controlling. Verify every additional binding remains present and editable, including modifier combinations.
4. Test with Mod Menu 18.0.2 and a large mod collection. Check multiple UI scales and window sizes.
5. Save the exact mod versions, latest.log, screenshots, and outcome for every check. Mark only observed results as passed.
