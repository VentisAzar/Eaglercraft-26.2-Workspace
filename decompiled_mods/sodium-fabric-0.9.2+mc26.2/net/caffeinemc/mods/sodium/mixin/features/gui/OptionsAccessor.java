package net.caffeinemc.mods.sodium.mixin.features.gui;

import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Options.class)
public interface OptionsAccessor {
   @Accessor("exclusiveFullscreenFromStartup")
   boolean sodium$initialExclusiveFullscreen();
}
