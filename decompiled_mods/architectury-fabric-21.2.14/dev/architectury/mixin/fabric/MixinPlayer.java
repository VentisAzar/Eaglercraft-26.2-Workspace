package dev.architectury.mixin.fabric;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.utils.value.FloatValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class MixinPlayer {
   @Inject(method = "tick", at = @At("HEAD"))
   private void preTick(CallbackInfo ci) {
      TickEvent.PLAYER_PRE.invoker().tick((Player)this);
   }

   @Inject(method = "tick", at = @At("RETURN"))
   private void postTick(CallbackInfo ci) {
      TickEvent.PLAYER_POST.invoker().tick((Player)this);
   }

   @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"), cancellable = true)
   private void drop(ItemStack itemStack, boolean bl, CallbackInfoReturnable<ItemEntity> cir) {
      if (cir.getReturnValue() != null && PlayerEvent.DROP_ITEM.invoker().drop((Player)this, (ItemEntity)cir.getReturnValue()).isFalse()) {
         cir.setReturnValue(null);
      }
   }

   @Inject(
      method = "interactOn",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;",
         ordinal = 0
      ),
      cancellable = true
   )
   private void entityInteract(Entity entity, InteractionHand interactionHand, Vec3 hitVec, CallbackInfoReturnable<InteractionResult> cir) {
      EventResult result = InteractionEvent.INTERACT_ENTITY.invoker().interact((Player)this, entity, interactionHand);
      if (result.isPresent()) {
         cir.setReturnValue(result.asMinecraft());
      }
   }

   @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
   private void breakSpeed(BlockState blockState, CallbackInfoReturnable<Float> cir) {
      final float[] speed = new float[]{cir.getReturnValueF()};
      EventResult result = PlayerEvent.BREAK_SPEED.invoker().breakSpeed((Player)this, blockState, null, new FloatValue() {
         @Override
         public float getAsFloat() {
            return speed[0];
         }

         public void accept(float value) {
            speed[0] = value;
         }
      });
      cir.setReturnValue(result.isFalse() ? -1.0F : speed[0]);
   }
}
