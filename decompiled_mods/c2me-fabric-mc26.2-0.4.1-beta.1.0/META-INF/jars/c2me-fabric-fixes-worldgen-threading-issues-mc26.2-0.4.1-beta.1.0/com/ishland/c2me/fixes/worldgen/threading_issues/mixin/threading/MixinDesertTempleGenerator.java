package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidPiece;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DesertPyramidPiece.class)
public abstract class MixinDesertTempleGenerator {
   private final AtomicReferenceArray<Boolean> hasPlacedChestAtomic = new AtomicReferenceArray<>(new Boolean[4]);

   @Inject(method = "<init>*", at = @At("RETURN"))
   private void onInit(CallbackInfo info) {
      for (int i = 0; i < this.hasPlacedChestAtomic.length(); i++) {
         if (this.hasPlacedChestAtomic.get(i) == null) {
            this.hasPlacedChestAtomic.set(i, false);
         }
      }
   }

   @Redirect(
      method = "*",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/DesertPyramidPiece;hasPlacedChest:[Z",
         opcode = 180,
         args = "array=set"
      )
   )
   @Dynamic
   private void redirectSetHasPlacedChest(boolean[] array, int index, boolean value) {
      this.hasPlacedChestAtomic.compareAndSet(index, false, value);
   }

   @Redirect(
      method = "*",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/DesertPyramidPiece;hasPlacedChest:[Z",
         opcode = 180,
         args = "array=get"
      )
   )
   @Dynamic
   private boolean redirectGetHasPlacedChest(boolean[] array, int index) {
      Boolean aBoolean = this.hasPlacedChestAtomic.get(index);
      return aBoolean != null ? aBoolean : false;
   }
}
