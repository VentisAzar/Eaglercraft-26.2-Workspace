package com.noxcrew.noxesium.core.fabric.mixin.feature.entity.trident;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundRiptidePacket;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
   @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   public boolean isInWaterOrRain(Player player, Operation<Boolean> original) {
      if ((Boolean)original.call(new Object[]{player})) {
         return true;
      } else if (!GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_RIPTIDE_TRIDENTS)) {
         return false;
      } else {
         return player != Minecraft.getInstance().player ? false : player.noxesium$hasTridentCoyoteTime();
      }
   }

   @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   public boolean canStartChargingTrident(Player player, Operation<Boolean> original) {
      return GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_RIPTIDE_TRIDENTS)
            && GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.RIPTIDE_PRE_CHARGING)
         ? true
         : (Boolean)original.call(new Object[]{player});
   }

   @WrapOperation(
      method = "releaseUsing",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
      )
   )
   public void playSound(
      Level instance,
      Entity ignored,
      Entity entity,
      SoundEvent soundEvent,
      SoundSource soundSource,
      float volume,
      float pitch,
      Operation<Void> original,
      @Local(argsOnly = true) ItemStack itemStack,
      @Local(argsOnly = true) Level level,
      @Local(argsOnly = true) LivingEntity livingEntity,
      @Local(argsOnly = true) int i
   ) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_RIPTIDE_TRIDENTS)
         && entity == player
         && player != null) {
         instance.playLocalSound(entity, soundEvent, soundSource, volume, pitch);
         livingEntity.noxesium$resetTridentCoyoteTime();
         NoxesiumServerboundNetworking.send(
            new ServerboundRiptidePacket(player.getUsedItemHand() == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : 40)
         );
      } else {
         original.call(new Object[]{instance, ignored, entity, soundEvent, soundSource, volume, pitch});
      }
   }
}
