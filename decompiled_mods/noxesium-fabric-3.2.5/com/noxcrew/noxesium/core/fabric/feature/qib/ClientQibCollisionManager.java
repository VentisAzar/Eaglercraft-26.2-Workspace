package com.noxcrew.noxesium.core.fabric.feature.qib;

import com.noxcrew.noxesium.api.feature.qib.QibEffect;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.AddVelocity;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.GivePotionEffect;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.PlaySound;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.RemoveAllPotionEffects;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.RemovePotionEffect;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundQibTriggeredPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundQibTriggeredPacket.Type;
import com.noxcrew.noxesium.core.nms.feature.qib.QibCollisionManager;
import com.noxcrew.noxesium.core.nms.feature.qib.SpatialTree;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClientQibCollisionManager extends QibCollisionManager {
   public ClientQibCollisionManager(@NotNull Player player, @NotNull SpatialTree spatialTree) {
      super(player, spatialTree);
   }

   @Nullable
   @Override
   protected Key getQibBehavior(Entity entity) {
      return (Key)entity.noxesium$getComponent(CommonEntityComponentTypes.QIB_BEHAVIOR);
   }

   @Override
   protected void onQibTriggered(Key behavior, Type type, int entityId) {
      super.onQibTriggered(behavior, type, entityId);
      NoxesiumServerboundNetworking.send(new ServerboundQibTriggeredPacket(behavior, type, entityId));
   }

   @Override
   protected void executeBehavior(Entity entity, QibEffect effect) {
      switch (effect) {
         case PlaySound playSound:
            this.player
               .level()
               .playLocalSound(
                  this.player,
                  SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(playSound.namespace(), playSound.path())),
                  SoundSource.PLAYERS,
                  playSound.volume(),
                  playSound.pitch()
               );
            break;
         case GivePotionEffect giveEffect:
            Reference<MobEffect> type = (Reference<MobEffect>)BuiltInRegistries.MOB_EFFECT
               .get(Identifier.fromNamespaceAndPath(giveEffect.namespace(), giveEffect.path()))
               .orElse(null);
            this.player
               .noxesium$addClientsidePotionEffect(
                  new MobEffectInstance(type, giveEffect.duration(), giveEffect.amplifier(), giveEffect.ambient(), giveEffect.visible(), giveEffect.showIcon())
               );
            break;
         case RemovePotionEffect removeEffect:
            this.player
               .noxesium$removeClientsidePotionEffect(
                  (Holder)BuiltInRegistries.MOB_EFFECT.get(Identifier.fromNamespaceAndPath(removeEffect.namespace(), removeEffect.path())).orElse(null)
               );
            break;
         case RemoveAllPotionEffects ignored:
            this.player.noxesium$clearClientsidePotionEffects();
            break;
         case AddVelocity addVelocity:
            this.player.push(addVelocity.x(), addVelocity.y(), addVelocity.z());
            break;
         default:
            super.executeBehavior(entity, effect);
      }
   }
}
