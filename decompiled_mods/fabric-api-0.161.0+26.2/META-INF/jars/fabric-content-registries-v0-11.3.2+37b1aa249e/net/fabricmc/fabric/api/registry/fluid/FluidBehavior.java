package net.fabricmc.fabric.api.registry.fluid;

import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.fabricmc.fabric.impl.content.registry.fluid.SimpleConfiguredFluidBehavior;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface FluidBehavior {
   FluidBehavior WATER_LIKE = SimpleConfiguredFluidBehavior.WATER_LIKE;

   void handleFluidInteractionUpdate(TagKey<Fluid> var1, Entity var2, EntityFluidInteraction var3, boolean var4);

   void travelInFluid(TagKey<Fluid> var1, LivingEntity var2, Vec3 var3, double var4, boolean var6, double var7);

   default void travelFlyingInFluid(TagKey<Fluid> fluid, LivingEntity entity, Vec3 input, float waterSpeed, float lavaSpeed, float airSpeed) {
      entity.moveRelative(waterSpeed, input);
      entity.move(MoverType.SELF, entity.getDeltaMovement());
      entity.setDeltaMovement(entity.getDeltaMovement().scale(0.8F));
   }

   default boolean canSwimInFluid(TagKey<Fluid> fluid, Entity entity) {
      return false;
   }

   default boolean shouldTryFloatingInFluid(TagKey<Fluid> fluid, Entity entity) {
      return true;
   }

   default boolean canMoveDownInFluid(TagKey<Fluid> fluid, Entity entity) {
      return false;
   }

   default boolean canDrownInFluid(TagKey<Fluid> fluid, LivingEntity entity) {
      return false;
   }

   default boolean canSupportBoat(TagKey<Fluid> fluid, Entity entity) {
      return false;
   }

   default boolean canSprintInFluid(TagKey<Fluid> fluid, LivingEntity entity) {
      return true;
   }

   default void onFluidEntered(TagKey<Fluid> fluid, Entity entity, boolean firstTick) {
   }

   default void onFluidExited(TagKey<Fluid> fluid, Entity entity) {
   }

   static FluidBehavior.Builder simple() {
      return new SimpleConfiguredFluidBehavior.Builder();
   }

   @NonExtendable
   interface Builder {
      FluidBehavior.Builder movementSpeed(float var1);

      FluidBehavior.Builder movementSpeed(ToFloatFunction<LivingEntity> var1);

      FluidBehavior.Builder movementSlowdown(float var1);

      FluidBehavior.Builder movementSlowdown(float var1, float var2);

      FluidBehavior.Builder movementSlowdown(ToFloatFunction<LivingEntity> var1);

      FluidBehavior.Builder movementSlowdown(FluidBehavior.Builder.MovementSlowdownFunction var1);

      FluidBehavior.Builder fallDistanceModifier(float var1);

      FluidBehavior.Builder gravityMultiplier(float var1);

      FluidBehavior.Builder flowingPushScale(double var1);

      FluidBehavior.Builder allowMovingDown(boolean var1);

      FluidBehavior.Builder allowBoats(boolean var1);

      FluidBehavior.Builder allowSwimming(boolean var1);

      FluidBehavior.Builder allowSprinting(boolean var1);

      FluidBehavior.Builder allowSprinting(Predicate<LivingEntity> var1);

      FluidBehavior.Builder allowSprinting(BiPredicate<TagKey<Fluid>, LivingEntity> var1);

      FluidBehavior.Builder makeMobsFloat(boolean var1);

      FluidBehavior.Builder makeRiddenMobsFloat(boolean var1);

      FluidBehavior.Builder enableDrowning(boolean var1);

      FluidBehavior.Builder onEnteredFluid(FluidBehavior.Builder.OnEnter var1);

      FluidBehavior.Builder onExitedFluid(FluidBehavior.Builder.OnExit var1);

      FluidBehavior build();

      interface MovementSlowdownFunction {
         Vec3 apply(LivingEntity var1, Vec3 var2, boolean var3, double var4, boolean var6);
      }

      interface OnEnter {
         void onFluidEntered(Entity var1, boolean var2);
      }

      interface OnExit {
         void onFluidExited(Entity var1);
      }
   }
}
