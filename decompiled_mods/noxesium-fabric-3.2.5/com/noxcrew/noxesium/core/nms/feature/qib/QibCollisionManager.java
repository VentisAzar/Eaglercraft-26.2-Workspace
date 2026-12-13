package com.noxcrew.noxesium.core.nms.feature.qib;

import com.noxcrew.noxesium.api.feature.qib.QibDefinition;
import com.noxcrew.noxesium.api.feature.qib.QibEffect;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.ApplyImpulse;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.Conditional;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.ConditionalMomentum;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.ModifyVelocity;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.Move;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.Multiple;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.SetVelocity;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.SetVelocityYawPitch;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.StartGliding;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.Stay;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.StopGliding;
import com.noxcrew.noxesium.api.feature.qib.QibEffect.Wait;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundQibTriggeredPacket.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.kyori.adventure.key.Key;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public abstract class QibCollisionManager {
   protected final Player player;
   protected final SpatialTree spatialTree;
   protected final Map<Key, AtomicInteger> collidingWithTypes = new HashMap<>();
   protected final Map<Entity, AtomicInteger> collidingWithEntities = new HashMap<>();
   protected final Set<Entity> triggeredJump = new HashSet<>();
   protected final List<Pair<AtomicInteger, Pair<Entity, QibEffect>>> pending = new ArrayList<>();

   public QibCollisionManager(@NotNull Player player, @NotNull SpatialTree spatialTree) {
      this.player = player;
      this.spatialTree = spatialTree;
   }

   public Player getPlayer() {
      return this.player;
   }

   public void tick() {
      this.tickEffects();
      Vec3 from = this.player.getPosition(0.0F);
      Vec3 to = this.player.getPosition(1.0F);
      double diffX = to.x - from.x;
      double diffY = to.y - from.y;
      double diffZ = to.z - from.z;
      double differenceLengthSquared = diffX * diffX + diffY * diffY + diffZ * diffZ;
      Set<Entity> entities = null;
      if (differenceLengthSquared >= 0.25) {
         EntityDimensions dimensions = this.player.getDimensions(this.player.getPose());
         Vec3 currentLocation = from;
         double differenceLength = Math.sqrt(differenceLengthSquared);
         double factor = 0.5 / differenceLength;
         double times = Math.ceil(differenceLength / 0.5) - 1.0;

         for (int i = 0; i < times; i++) {
            currentLocation = currentLocation.add(diffX * factor, diffY * factor, diffZ * factor);
            if (entities == null) {
               entities = this.spatialTree.findEntities(dimensions.makeBoundingBox(currentLocation));
            } else {
               entities.addAll(this.spatialTree.findEntities(dimensions.makeBoundingBox(currentLocation)));
            }
         }
      }

      if (entities == null) {
         entities = this.spatialTree.findEntities(this.player.getBoundingBox());
      } else {
         entities.addAll(this.spatialTree.findEntities(this.player.getBoundingBox()));
      }

      this.checkForCollisions(entities);
   }

   @Nullable
   protected abstract Key getQibBehavior(Entity var1);

   public boolean onAttackItemBehavior(Player player, Key behavior) {
      QibDefinition definition = (QibDefinition)NoxesiumRegistries.QIB_EFFECTS.getByKey(behavior);
      if (definition == null) {
         return false;
      } else if (definition.onAttack() != null) {
         this.onQibTriggered(behavior, Type.ATTACK_BEHAVIOR, player.getId());
         this.executeBehavior(player, definition.onAttack());
         return true;
      } else {
         return false;
      }
   }

   public boolean onUseItemBehavior(Player player, Key behavior) {
      QibDefinition definition = (QibDefinition)NoxesiumRegistries.QIB_EFFECTS.getByKey(behavior);
      if (definition == null) {
         return false;
      } else if (definition.onUse() != null) {
         this.onQibTriggered(behavior, Type.USE_BEHAVIOR, player.getId());
         this.executeBehavior(player, definition.onUse());
         return true;
      } else {
         return false;
      }
   }

   public void onPlayerJump() {
      if (this.player.getVehicle() == null) {
         for (Entity entity : this.collidingWithEntities.keySet()) {
            if (!this.triggeredJump.contains(entity)) {
               Key behavior = this.getQibBehavior(entity);
               if (behavior != null) {
                  QibDefinition definition = (QibDefinition)NoxesiumRegistries.QIB_EFFECTS.getByKey(behavior);
                  if (definition != null && definition.onJump() != null) {
                     this.onQibTriggered(behavior, Type.JUMP, entity.getId());
                     this.executeBehavior(entity, definition.onJump());
                     this.triggeredJump.add(entity);
                  }
               }
            }
         }
      }
   }

   private void tickEffects() {
      this.collidingWithTypes.values().forEach(AtomicInteger::incrementAndGet);
      this.collidingWithEntities.values().forEach(AtomicInteger::incrementAndGet);
      Iterator<Pair<AtomicInteger, Pair<Entity, QibEffect>>> iterator = this.pending.iterator();

      while (iterator.hasNext()) {
         Pair<AtomicInteger, Pair<Entity, QibEffect>> pair = iterator.next();
         if (((AtomicInteger)pair.getKey()).decrementAndGet() <= 0) {
            Pair<Entity, QibEffect> value = (Pair<Entity, QibEffect>)pair.getValue();
            iterator.remove();
            this.executeBehavior((Entity)value.getLeft(), (QibEffect)value.getRight());
         }
      }
   }

   private void checkForCollisions(Set<Entity> entities) {
      ArrayList<Key> collidingTypes = new ArrayList<>();

      for (Entity entity : entities) {
         Key behavior = this.getQibBehavior(entity);
         if (behavior != null) {
            QibDefinition definition = (QibDefinition)NoxesiumRegistries.QIB_EFFECTS.getByKey(behavior);
            if (definition != null) {
               if ((
                     !definition.triggerEnterLeaveOnSwitch() && !this.collidingWithTypes.containsKey(behavior)
                        || definition.triggerEnterLeaveOnSwitch() && !this.collidingWithEntities.containsKey(entity)
                  )
                  && definition.onEnter() != null) {
                  this.onQibTriggered(behavior, Type.ENTER, entity.getId());
                  this.executeBehavior(entity, definition.onEnter());
               }

               if (definition.whileInside() != null) {
                  this.onQibTriggered(behavior, Type.INSIDE, entity.getId());
                  this.executeBehavior(entity, definition.whileInside());
               }

               collidingTypes.add(behavior);
               this.collidingWithTypes.putIfAbsent(behavior, new AtomicInteger());
               this.collidingWithEntities.putIfAbsent(entity, new AtomicInteger());
            }
         }
      }

      this.collidingWithTypes.keySet().retainAll(collidingTypes);
      Iterator<Entity> iterator = this.collidingWithEntities.keySet().iterator();

      while (iterator.hasNext()) {
         Entity collision = iterator.next();
         if (!entities.contains(collision)) {
            iterator.remove();
            this.triggeredJump.remove(collision);
            Key behavior = this.getQibBehavior(collision);
            if (behavior != null) {
               QibDefinition definition = (QibDefinition)NoxesiumRegistries.QIB_EFFECTS.getByKey(behavior);
               if (definition != null
                  && (
                     !definition.triggerEnterLeaveOnSwitch() && !this.collidingWithTypes.containsKey(behavior)
                        || definition.triggerEnterLeaveOnSwitch() && !this.collidingWithEntities.containsKey(collision)
                  )
                  && definition.onLeave() != null) {
                  this.onQibTriggered(behavior, Type.LEAVE, collision.getId());
                  this.executeBehavior(collision, definition.onLeave());
               }
            }
         }
      }
   }

   protected void executeBehavior(Entity entity, QibEffect effect) {
      switch (effect) {
         case Multiple multiple:
            for (QibEffect nested : multiple.effects()) {
               this.executeBehavior(entity, nested);
            }
            break;
         case Stay stay:
            int timeSpent = stay.global()
               ? this.collidingWithTypes.getOrDefault(this.getQibBehavior(entity), new AtomicInteger()).get()
               : this.collidingWithEntities.getOrDefault(entity, new AtomicInteger()).get();
            if (timeSpent >= stay.ticks()) {
               this.executeBehavior(entity, stay.effect());
            }
            break;
         case Wait wait:
            this.pending.add(Pair.of(new AtomicInteger(wait.ticks()), Pair.of(entity, wait.effect())));
            break;
         case Conditional conditional:
            boolean result = switch (conditional.condition()) {
               case IS_GLIDING -> this.player.isFallFlying();
               case IS_RIPTIDING -> this.player.isAutoSpinAttack();
               case IS_IN_AIR -> !this.player.onGround();
               case IS_ON_GROUND -> this.player.onGround();
               case IS_IN_WATER -> this.player.isInWater();
               case IS_IN_WATER_OR_RAIN -> this.player.isInWaterOrRain();
               case IS_IN_VEHICLE -> this.player.isPassenger();
               case IS_FLYING -> this.player.getAbilities().flying;
               default -> throw new MatchException(null, null);
            };
            if (result == conditional.value()) {
               this.executeBehavior(entity, conditional.effect());
            }
            break;
         case Move move:
            this.player.move(MoverType.SELF, new Vec3(move.x(), move.y(), move.z()));
            break;
         case SetVelocity setVelocity:
            this.player.setDeltaMovement(setVelocity.x(), setVelocity.y(), setVelocity.z());
            this.player.hurtMarked = true;
            this.player.needsSync = true;
            break;
         case SetVelocityYawPitch setVelocityYawPitch:
            double yawRad = Math.toRadians(setVelocityYawPitch.yaw() + (setVelocityYawPitch.yawRelative() ? this.player.yRotO : 0.0F));
            double pitchRad = Math.toRadians(setVelocityYawPitch.pitch() + (setVelocityYawPitch.pitchRelative() ? this.player.xRotO : 0.0F));
            double x = -Math.cos(pitchRad) * Math.sin(yawRad);
            double y = -Math.sin(pitchRad);
            double z = Math.cos(pitchRad) * Math.cos(yawRad);
            this.player
               .setDeltaMovement(
                  Math.clamp(x * setVelocityYawPitch.strength(), -setVelocityYawPitch.limit(), setVelocityYawPitch.limit()),
                  Math.clamp(y * setVelocityYawPitch.strength(), -setVelocityYawPitch.limit(), setVelocityYawPitch.limit()),
                  Math.clamp(z * setVelocityYawPitch.strength(), -setVelocityYawPitch.limit(), setVelocityYawPitch.limit())
               );
            this.player.needsSync = true;
            this.player.hurtMarked = true;
            break;
         case ModifyVelocity modifyVelocity:
            Vec3 current = this.player.getDeltaMovement();
            this.player
               .setDeltaMovement(
                  modifyVelocity.xOp().apply(current.x, modifyVelocity.x()),
                  modifyVelocity.yOp().apply(current.y, modifyVelocity.y()),
                  modifyVelocity.zOp().apply(current.z, modifyVelocity.z())
               );
            this.player.hurtMarked = true;
            this.player.needsSync = true;
            break;
         case ApplyImpulse applyImpulse:
            Vector3f direction = applyImpulse.direction();
            Vector3f scale = applyImpulse.scale();
            Vec3 lookAngle = this.player.getLookAngle();
            Vec3 impulse = lookAngle.addLocalCoordinates(new Vec3(direction.x, direction.y, direction.z)).multiply(new Vec3(scale.x, scale.y, scale.z));
            this.player.addDeltaMovement(impulse);
            this.player.hurtMarked = true;
            this.player.needsSync = true;
            break;
         case StartGliding startGliding:
            if (!this.player.isFallFlying()) {
               this.player.startFallFlying();
            }
            break;
         case StopGliding stopGliding:
            this.player.stopFallFlying();
            break;
         case ConditionalMomentum conditionalMomentum:
            float playerValue = conditionalMomentum.axis().select(this.player.getDeltaMovement().toVector3f());
            switch (conditionalMomentum.relative()) {
               case LESSER:
                  if (playerValue < conditionalMomentum.value()) {
                     this.executeBehavior(entity, conditionalMomentum.effect());
                  }

                  return;
               case EQUAL:
                  if (Mth.equal(playerValue, conditionalMomentum.value())) {
                     this.executeBehavior(entity, conditionalMomentum.effect());
                  }

                  return;
               case GREATER:
                  if (playerValue > conditionalMomentum.value()) {
                     this.executeBehavior(entity, conditionalMomentum.effect());
                  }

                  return;
               default:
                  return;
            }
         default:
            throw new IllegalStateException("Unexpected value: " + effect);
      }
   }

   protected void onQibTriggered(Key behavior, Type type, int entityId) {
   }
}
