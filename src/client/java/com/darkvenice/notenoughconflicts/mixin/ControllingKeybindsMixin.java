package com.darkvenice.notenoughconflicts.mixin;

import com.darkvenice.notenoughconflicts.gui.ControllingEntryFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Coerce;

import java.util.List;

/** Optional adapter for Controlling's existing NewKeyBindsScreen search/list pipeline. */
@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.NewKeyBindsScreen", remap = false)
public abstract class ControllingKeybindsMixin {
    @Redirect(
            method = "filterKeys(Ljava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lcom/blamejared/controlling/client/CustomList;getAllEntries()Ljava/util/List;"),
            require = 0,
            remap = false
    )
    private List<?> nec$filterControllingEntries(@Coerce Object list) {
        return ControllingEntryFilter.filter(list);
    }
}
