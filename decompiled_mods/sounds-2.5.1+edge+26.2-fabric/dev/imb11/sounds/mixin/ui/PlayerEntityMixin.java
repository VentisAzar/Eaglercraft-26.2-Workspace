package dev.imb11.sounds.mixin.ui;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(Player.class)
abstract class PlayerEntityMixin extends LivingEntity {
   protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
      super(entityType, world);
   }

   @Inject(method = "drop", at = @At("HEAD"))
   protected void $drop_item_sound_effect(ItemStack stack, boolean throwRandomly, CallbackInfoReturnable<ItemEntity> cir) {
   }
}
