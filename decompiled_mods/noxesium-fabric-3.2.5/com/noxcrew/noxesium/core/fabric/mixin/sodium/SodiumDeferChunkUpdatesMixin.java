package com.noxcrew.noxesium.core.fabric.mixin.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.caffeinemc.mods.sodium.client.gui.SodiumOptions.PerformanceSettings;
import net.caffeinemc.mods.sodium.client.render.chunk.DeferMode;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = RenderSectionManager.class, remap = false)
public class SodiumDeferChunkUpdatesMixin {
   @WrapOperation(
      method = "getDeferModeForPendingUpdate",
      at = @At(
         value = "FIELD",
         target = "Lnet/caffeinemc/mods/sodium/client/gui/SodiumOptions$PerformanceSettings;chunkBuildDeferMode:Lnet/caffeinemc/mods/sodium/client/render/chunk/DeferMode;",
         opcode = 180
      )
   )
   private static DeferMode overrideDeferChunkUpdates(PerformanceSettings instance, Operation<DeferMode> original) {
      return GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DISABLE_DEFERRED_CHUNK_UPDATES)
         ? DeferMode.ZERO_FRAMES
         : (DeferMode)original.call(new Object[]{instance});
   }
}
