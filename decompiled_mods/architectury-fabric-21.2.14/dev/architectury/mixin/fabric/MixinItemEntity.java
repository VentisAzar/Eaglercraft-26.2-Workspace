package dev.architectury.mixin.fabric;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class MixinItemEntity {
   @Unique
   private ItemStack cache;

   @Shadow
   public abstract ItemStack getItem();

   @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"), cancellable = true)
   private void prePickup(Player player, CallbackInfo ci) {
      this.cache = this.getItem().copy();
      EventResult canPickUp = PlayerEvent.PICKUP_ITEM_PRE.invoker().canPickup(player, (ItemEntity)this, this.getItem());
      if (canPickUp.isFalse()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "playerTouch",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;take(Lnet/minecraft/world/entity/Entity;I)V")
   )
   private void pickup(Player player, CallbackInfo ci) {
      if (this.cache != null) {
         PlayerEvent.PICKUP_ITEM_POST.invoker().pickup(player, (ItemEntity)this, this.cache);
      }

      this.cache = null;
   }
}
