package com.noxcrew.noxesium.core.fabric.mixin.feature.qib;

import com.noxcrew.noxesium.core.fabric.feature.qib.HitboxHelper;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Interaction.class)
public abstract class QibInteractionMixin {
   @Inject(method = "skipAttackInteraction", at = @At("HEAD"), cancellable = true)
   public void skipAttackInteraction(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      Interaction interaction = (Interaction)this;
      if (interaction.noxesium$hasComponent(CommonEntityComponentTypes.QIB_BEHAVIOR)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
   public void interact(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
      Interaction interaction = (Interaction)this;
      if (interaction.noxesium$hasComponent(CommonEntityComponentTypes.QIB_BEHAVIOR)) {
         cir.setReturnValue(InteractionResult.PASS);
      }
   }

   @Inject(method = "makeBoundingBox", at = @At("HEAD"), cancellable = true)
   public void makeBoundingBox(Vec3 position, CallbackInfoReturnable<AABB> cir) {
      AABB override = HitboxHelper.getBoundingBox((Interaction)this, position);
      if (override != null) {
         cir.setReturnValue(override);
      }
   }
}
