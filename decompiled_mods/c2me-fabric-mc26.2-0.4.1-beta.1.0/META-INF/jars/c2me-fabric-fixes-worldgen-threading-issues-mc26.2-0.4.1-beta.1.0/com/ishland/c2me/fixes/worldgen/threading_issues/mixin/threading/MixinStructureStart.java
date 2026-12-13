package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StructureStart.class)
public class MixinStructureStart {
   private final AtomicInteger referencesAtomic = new AtomicInteger();

   @Redirect(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/StructureStart;references:I", opcode = 180))
   @Dynamic
   private int redirectGetReferences(StructureStart structureStart) {
      return this.referencesAtomic.get();
   }

   @Overwrite
   public void addReference() {
      this.referencesAtomic.incrementAndGet();
   }
}
