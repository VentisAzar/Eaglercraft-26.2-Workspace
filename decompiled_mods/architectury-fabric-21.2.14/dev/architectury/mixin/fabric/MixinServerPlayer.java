package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.PlayerEvent;
import java.util.OptionalInt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class MixinServerPlayer {
   @Inject(method = "restoreFrom", at = @At("RETURN"))
   private void restoreFrom(ServerPlayer serverPlayer, boolean bl, CallbackInfo ci) {
      PlayerEvent.PLAYER_CLONE.invoker().clone(serverPlayer, (ServerPlayer)this, bl);
   }

   @Inject(method = "openMenu", at = @At("RETURN"))
   private void openMenu(MenuProvider menuProvider, CallbackInfoReturnable<OptionalInt> cir) {
      if (((OptionalInt)cir.getReturnValue()).isPresent()) {
         PlayerEvent.OPEN_MENU.invoker().open((ServerPlayer)this, ((ServerPlayer)this).containerMenu);
      }
   }

   @Inject(method = "openHorseInventory", at = @At("RETURN"))
   private void openHorseInventory(AbstractHorse abstractHorse, Container container, CallbackInfo ci) {
      PlayerEvent.OPEN_MENU.invoker().open((ServerPlayer)this, ((ServerPlayer)this).containerMenu);
   }

   @Inject(
      method = "doCloseContainer",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;removed(Lnet/minecraft/world/entity/player/Player;)V",
         shift = Shift.AFTER
      )
   )
   private void doCloseContainer(CallbackInfo ci) {
      PlayerEvent.CLOSE_MENU.invoker().close((ServerPlayer)this, ((ServerPlayer)this).containerMenu);
   }

   @Inject(method = "triggerDimensionChangeTriggers", at = @At("HEAD"))
   private void changeDimension(ServerLevel serverLevel, CallbackInfo ci) {
      PlayerEvent.CHANGE_DIMENSION.invoker().change((ServerPlayer)this, serverLevel.dimension(), ((ServerPlayer)this).level().dimension());
   }

   @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"), cancellable = true)
   private void dropItem(ItemStack itemStack, boolean bl, boolean bl2, CallbackInfoReturnable<ItemEntity> cir) {
      if (cir.getReturnValue() != null && PlayerEvent.DROP_ITEM.invoker().drop((ServerPlayer)this, (ItemEntity)cir.getReturnValue()).isFalse()) {
         cir.setReturnValue(null);
      }
   }
}
