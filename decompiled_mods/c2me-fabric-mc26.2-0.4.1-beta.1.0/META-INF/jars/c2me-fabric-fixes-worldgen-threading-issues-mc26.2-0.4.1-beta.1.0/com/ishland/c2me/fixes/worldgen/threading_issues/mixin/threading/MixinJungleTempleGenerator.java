package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.level.levelgen.structure.structures.JungleTemplePiece;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(JungleTemplePiece.class)
public class MixinJungleTempleGenerator {
   private final AtomicBoolean placedMainChestAtomic = new AtomicBoolean();
   private final AtomicBoolean placedHiddenChestAtomic = new AtomicBoolean();
   private final AtomicBoolean placedTrap1Atomic = new AtomicBoolean();
   private final AtomicBoolean placedTrap2Atomic = new AtomicBoolean();

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedMainChest:Z", opcode = 181)
   )
   @Dynamic
   private void redirectSetPlacedMainChest(JungleTemplePiece jungleTempleGenerator, boolean value) {
      this.placedMainChestAtomic.compareAndSet(false, value);
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedMainChest:Z", opcode = 180)
   )
   @Dynamic
   private boolean redirectGetPlacedMainChest(JungleTemplePiece jungleTempleGenerator) {
      return this.placedMainChestAtomic.get();
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedHiddenChest:Z", opcode = 181)
   )
   @Dynamic
   private void redirectSetHiddenChest(JungleTemplePiece jungleTempleGenerator, boolean value) {
      this.placedHiddenChestAtomic.compareAndSet(false, value);
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedHiddenChest:Z", opcode = 180)
   )
   @Dynamic
   private boolean redirectGetHiddenChest(JungleTemplePiece jungleTempleGenerator) {
      return this.placedHiddenChestAtomic.get();
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedTrap1:Z", opcode = 181)
   )
   @Dynamic
   private void redirectSetPlacedTrap1(JungleTemplePiece jungleTempleGenerator, boolean value) {
      this.placedTrap1Atomic.compareAndSet(false, value);
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedTrap1:Z", opcode = 180)
   )
   @Dynamic
   private boolean redirectGetPlacedTrap1(JungleTemplePiece jungleTempleGenerator) {
      return this.placedTrap1Atomic.get();
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedTrap2:Z", opcode = 181)
   )
   @Dynamic
   private void redirectSetPlacedTrap2(JungleTemplePiece jungleTempleGenerator, boolean value) {
      this.placedTrap2Atomic.compareAndSet(false, value);
   }

   @Redirect(
      method = "*",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JungleTemplePiece;placedTrap2:Z", opcode = 180)
   )
   @Dynamic
   private boolean redirectGetPlacedTrap2(JungleTemplePiece jungleTempleGenerator) {
      return this.placedTrap2Atomic.get();
   }
}
