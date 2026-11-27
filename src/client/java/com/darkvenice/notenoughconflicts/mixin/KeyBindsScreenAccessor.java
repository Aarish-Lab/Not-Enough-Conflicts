package com.darkvenice.notenoughconflicts.mixin;

import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.gui.screens.options.controls.KeyBindsScreen")
public interface KeyBindsScreenAccessor {
    @Accessor("keyBindsList")
    KeyBindsList nec$getKeyBindsList();
}
