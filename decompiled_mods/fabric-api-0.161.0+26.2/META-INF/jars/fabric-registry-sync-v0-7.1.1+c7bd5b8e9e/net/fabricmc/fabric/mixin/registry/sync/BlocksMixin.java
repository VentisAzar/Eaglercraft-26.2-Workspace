package net.fabricmc.fabric.mixin.registry.sync;

import java.util.Iterator;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Blocks.class)
public class BlocksMixin {
   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void initShapeCache(CallbackInfo ci) {
      RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK).register((RegistryEntryAddedCallback<Block>)(rawId, id, block) -> {
         Iterator i$ = block.getStateDefinition().getPossibleStates().iterator();

         while (i$.hasNext()) {
            BlockState state = (BlockState)i$.next();
            state.initCache();
         }
      });
   }
}
