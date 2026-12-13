package net.fabricmc.fabric.mixin.event.interaction.client;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
   @Accessor("clickCount")
   int fabric_getTimesPressed();
}
