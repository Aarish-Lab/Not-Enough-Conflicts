package com.darkvenice.notenoughconflicts.mixin;

import com.darkvenice.notenoughconflicts.config.ModConfig;
import com.darkvenice.notenoughconflicts.discovery.KeybindDiscovery;
import com.darkvenice.notenoughconflicts.gui.ControlsTabState;
import com.darkvenice.notenoughconflicts.gui.FinderScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = OptionsSubScreen.class, remap = false)
public abstract class KeybindsScreenMixin {
    @Unique private List<Button> nec$tabButtons;
    @Unique private Button nec$previousPage;
    @Unique private Button nec$nextPage;
    @Unique private Button nec$emptyStateButton;
    @Unique private EditBox nec$searchBox;
    @Unique private List<String> nec$tabIds;
    @Unique private Object nec$vanillaList;
    @Unique private List<Object> nec$vanillaEntrySnapshot;
    @Unique private static final int NEC_TABS_PER_PAGE = 5;

    @Unique
    private int nec$width() {
        return ((ScreenAccessor) (Object) this).nec$getScreenWidth();
    }

    @Unique
    private int nec$height() {
        return ((ScreenAccessor) (Object) this).nec$getScreenHeight();
    }

    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private void nec$installNativeControlsTabs(CallbackInfo ci) {
        if (!((Object) this instanceof KeyBindsScreen)) {
            return;
        }
        Screen self = (Screen) (Object) this;
        // Mixin instance fields are injected without running this mixin's field initializers.
        nec$tabButtons = new ArrayList<>();
        nec$tabIds = new ArrayList<>();
        nec$tabIds.add("*");
        nec$tabIds.addAll(KeybindDiscovery.registeredModIds());
        if (!nec$tabIds.contains(ControlsTabState.selectedMod())) {
            ControlsTabState.select("*");
        }
        int maxPage = Math.max(0, (nec$tabIds.size() - 1) / NEC_TABS_PER_PAGE);
        ControlsTabState.setPage(Math.min(ControlsTabState.page(), maxPage));

        boolean controllingLoaded = FabricLoader.getInstance().isModLoaded("controlling");
        // Keep the tab strip out of the vanilla footer. Controlling uses its own larger header/footer.
        if (controllingLoaded) {
            nec$resizeVanillaList(72, nec$height() - 56);
        } else {
            nec$resizeVanillaList(32, nec$height() - 88);
            nec$captureVanillaEntries();
        }

        if (!controllingLoaded) {
            nec$searchBox = new EditBox(Minecraft.getInstance().font,
                    nec$width() / 2 - 104, nec$height() - 84, 208, 18,
                    Component.literal("Search this mod's controls"));
            nec$searchBox.setMaxLength(80);
            nec$searchBox.setValue(ControlsTabState.searchQuery());
            nec$searchBox.setResponder(value -> {
                ControlsTabState.setSearchQuery(value);
                nec$refreshVanillaList();
            });
            ((ScreenAccessor) (Object) this).nec$addRenderableWidget(nec$searchBox);
        } else {
            // Controlling already owns the native search field. Do not leave a stale second query active.
            ControlsTabState.setSearchQuery("");
            nec$searchBox = null;
        }

        int y = controllingLoaded ? 50 : nec$height() - 57;
        int slotWidth = Math.min(92, Math.max(44, (nec$width() - 54) / NEC_TABS_PER_PAGE));
        int totalWidth = slotWidth * NEC_TABS_PER_PAGE + 44;
        int x = Math.max(4, (nec$width() - totalWidth) / 2);
        nec$previousPage = Button.builder(Component.literal("‹"), b -> {
            ControlsTabState.setPage(Math.max(0, ControlsTabState.page() - 1));
            nec$updateTabLabels();
        }).bounds(x, y, 20, 20).build();
        ((ScreenAccessor) (Object) this).nec$addRenderableWidget(nec$previousPage);
        x += 22;

        nec$tabButtons.clear();
        for (int slot = 0; slot < NEC_TABS_PER_PAGE; slot++) {
            final int visibleSlot = slot;
            Button tab = Button.builder(Component.literal("—"), b -> {
                int index = ControlsTabState.page() * NEC_TABS_PER_PAGE + visibleSlot;
                if (index < nec$tabIds.size()) {
                    ControlsTabState.select(nec$tabIds.get(index));
                    nec$refreshVanillaList();
                    nec$updateTabLabels();
                }
            }).bounds(x + slot * slotWidth, y, slotWidth - 2, 20).build();
            nec$tabButtons.add(tab);
            ((ScreenAccessor) (Object) this).nec$addRenderableWidget(tab);
        }

        nec$nextPage = Button.builder(Component.literal("›"), b -> {
            ControlsTabState.setPage(Math.min(maxPage, ControlsTabState.page() + 1));
            nec$updateTabLabels();
        }).bounds(x + NEC_TABS_PER_PAGE * slotWidth, y, 20, 20).build();
        ((ScreenAccessor) (Object) this).nec$addRenderableWidget(nec$nextPage);
        nec$updateTabLabels();

        nec$emptyStateButton = Button.builder(
                        Component.literal("No keybindings registered for this mod"), b -> {})
                .bounds(Math.max(4, nec$width() / 2 - 132), nec$height() / 2,
                        Math.min(264, nec$width() - 8), 20)
                .build();
        nec$emptyStateButton.active = false;
        nec$emptyStateButton.visible = false;
        ((ScreenAccessor) (Object) this).nec$addRenderableWidget(nec$emptyStateButton);

        if (ModConfig.get().showControlsButton) {
            int finderX = Math.min(nec$width() - 24, nec$width() / 2 + (controllingLoaded ? 172 : 102));
            Button finder = Button.builder(Component.literal("⌕"), b ->
                    Minecraft.getInstance().setScreen(new FinderScreen((Screen) (Object) this)))
                    .bounds(finderX, 20, 20, 20).build();
            ((ScreenAccessor) (Object) this).nec$addRenderableWidget(finder);
        }
        nec$refreshVanillaList();
    }

    @Unique
    private void nec$updateTabLabels() {
        int start = ControlsTabState.page() * NEC_TABS_PER_PAGE;
        for (int slot = 0; slot < nec$tabButtons.size(); slot++) {
            int index = start + slot;
            Button button = nec$tabButtons.get(slot);
            if (index >= nec$tabIds.size()) {
                button.visible = false;
                button.active = false;
                continue;
            }
            button.visible = true;
            button.active = true;
            String id = nec$tabIds.get(index);
            String label = "*".equals(id) ? "All" : KeybindDiscovery.displayName(id);
            int maxChars = Math.max(5, (button.getWidth() - 10) / 6);
            if (label.length() > maxChars) {
                label = label.substring(0, Math.max(3, maxChars - 1)) + "…";
            }
            if (id.equals(ControlsTabState.selectedMod())) {
                label = "• " + label;
            }
            button.setMessage(Component.literal(label));
        }
        if (nec$previousPage != null) {
            nec$previousPage.active = ControlsTabState.page() > 0;
        }
        if (nec$nextPage != null) {
            nec$nextPage.active = (start + NEC_TABS_PER_PAGE) < nec$tabIds.size();
        }
    }

    @Unique
    private void nec$refreshVanillaList() {
        try {
            if (FabricLoader.getInstance().isModLoaded("controlling")) {
                // Keep Controlling's own list/search pipeline; its optional adapter filters the source entries.
                this.getClass().getMethod("filterKeys").invoke(this);
                nec$updateEmptyState();
                return;
            }
            nec$applyVanillaEntries();
        } catch (Throwable error) {
            System.err.println("[Not Enough Conflicts] Could not refresh the native key list: "
                    + error.getMessage());
        }
    }

    @Unique
    private void nec$resizeVanillaList(int top, int bottom) {
        try {
            KeyBindsList list = ((KeyBindsScreenAccessor) (Object) this).nec$getKeyBindsList();
            if (list == null) {
                return;
            }
            list.updateSizeAndPosition(nec$width(), bottom - top, top);
        } catch (Throwable error) {
            System.err.println("[Not Enough Conflicts] Could not resize the native key list: "
                    + error.getMessage());
        }
    }

    @Unique
    private void nec$captureVanillaEntries() {
        try {
            KeyBindsList list = ((KeyBindsScreenAccessor) (Object) this).nec$getKeyBindsList();
            if (list == null) {
                return;
            }
            nec$vanillaList = list;
            nec$vanillaEntrySnapshot =
                    new ArrayList<>(((AbstractSelectionListAccessor) (Object) list).nec$getChildren());
        } catch (Throwable error) {
            nec$vanillaList = null;
            nec$vanillaEntrySnapshot = null;
            System.err.println("[Not Enough Conflicts] Could not snapshot native key rows: "
                    + error.getMessage());
        }
    }

    @Unique
    private void nec$applyVanillaEntries() {
        try {
            KeyBindsList list = ((KeyBindsScreenAccessor) (Object) this).nec$getKeyBindsList();
            if (list == null) {
                return;
            }
            if (list != nec$vanillaList || nec$vanillaEntrySnapshot == null) {
                nec$captureVanillaEntries();
            }
            if (nec$vanillaEntrySnapshot == null) {
                return;
            }
            List<Object> children = ((AbstractSelectionListAccessor) (Object) list).nec$getChildren();
            List<?> filtered = com.darkvenice.notenoughconflicts.gui.ControllingEntryFilter
                    .filterEntries(nec$vanillaEntrySnapshot);
            children.clear();
            children.addAll(filtered);
            nec$updateEmptyState();
        } catch (Throwable error) {
            System.err.println("[Not Enough Conflicts] Could not apply native tab filter: "
                    + error.getMessage());
        }
    }

    @Unique
    private void nec$updateEmptyState() {
        if (nec$emptyStateButton == null) {
            return;
        }
        try {
            KeyBindsList list = ((KeyBindsScreenAccessor) (Object) this).nec$getKeyBindsList();
            if (list == null) {
                return;
            }
            boolean hasRows = ((AbstractSelectionListAccessor) (Object) list).nec$getChildren().stream()
                    .anyMatch(com.darkvenice.notenoughconflicts.gui.ControllingEntryFilter::hasKeyRow);
            nec$emptyStateButton.visible = !hasRows;
            String message = ControlsTabState.searchQuery().isBlank()
                    ? "No keybindings registered in this tab"
                    : "No keybindings match this search";
            nec$emptyStateButton.setMessage(Component.literal(message));
        } catch (Throwable error) {
            nec$emptyStateButton.visible = false;
        }
    }
}
