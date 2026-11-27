package com.darkvenice.notenoughconflicts.mixin;

import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(AbstractSelectionList.class)
public interface AbstractSelectionListAccessor {
    @Invoker("updateSize")
    void nec$updateSize(int width, int height, int top, int bottom);

    @Accessor("children")
    List<Object> nec$getChildren();
}
