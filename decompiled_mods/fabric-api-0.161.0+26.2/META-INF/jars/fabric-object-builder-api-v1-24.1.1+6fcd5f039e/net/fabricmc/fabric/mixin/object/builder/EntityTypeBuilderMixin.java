package net.fabricmc.fabric.mixin.object.builder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.types.Type;
import java.util.Objects;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.fabricmc.fabric.impl.object.builder.FabricEntityTypeImpl;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType.Builder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Builder.class)
public abstract class EntityTypeBuilderMixin<T extends Entity> implements FabricEntityType.Builder<T>, FabricEntityTypeImpl.Builder {
   @Unique
   private @Nullable Boolean alwaysUpdateVelocity = null;
   @Unique
   private @Nullable Boolean canPotentiallyExecuteCommands = null;
   @Unique
   private FabricEntityTypeImpl.Builder.Living<? extends LivingEntity> livingBuilder = null;
   @Unique
   private FabricEntityTypeImpl.Builder.Mob<? extends net.minecraft.world.entity.Mob> mobBuilder = null;

   @Shadow
   public abstract EntityType<T> build(ResourceKey<EntityType<?>> var1);

   @Override
   public Builder<T> alwaysUpdateVelocity(boolean alwaysUpdateVelocity) {
      this.alwaysUpdateVelocity = alwaysUpdateVelocity;
      return (Builder<T>)this;
   }

   @Override
   public Builder<T> canPotentiallyExecuteCommands(boolean canPotentiallyExecuteCommands) {
      this.canPotentiallyExecuteCommands = canPotentiallyExecuteCommands;
      return (Builder<T>)this;
   }

   @Inject(method = "build", at = @At("RETURN"))
   private void applyChildBuilders(ResourceKey<EntityType<?>> resourceKey, CallbackInfoReturnable<EntityType<T>> cir) {
      if (cir.getReturnValue() instanceof FabricEntityTypeImpl entityType) {
         entityType.fabric_setAlwaysUpdateVelocity(this.alwaysUpdateVelocity);
         entityType.fabric_setCanPotentiallyExecuteCommands(this.canPotentiallyExecuteCommands);
         if (this.livingBuilder != null) {
            this.livingBuilder.onBuild(castLiving((EntityType<?>)cir.getReturnValue()));
         }

         if (this.mobBuilder != null) {
            this.mobBuilder.onBuild(castMob((EntityType<?>)cir.getReturnValue()));
         }
      } else {
         throw new IllegalStateException();
      }
   }

   @Unique
   private static <T extends LivingEntity> EntityType<T> castLiving(EntityType<?> type) {
      return (EntityType<T>)type;
   }

   @Unique
   private static <T extends net.minecraft.world.entity.Mob> EntityType<T> castMob(EntityType<?> type) {
      return (EntityType<T>)type;
   }

   @WrapOperation(
      method = "build",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/Util;fetchChoiceType(Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)Lcom/mojang/datafixers/types/Type;"
      )
   )
   private @Nullable Type<?> allowNoModdedDatafixers(
      TypeReference typeReference, String id, Operation<Type<?>> original, @Local(argsOnly = true) ResourceKey<EntityType<?>> resourceKey
   ) {
      return !resourceKey.identifier().getNamespace().equals("minecraft") ? null : (Type)original.call(new Object[]{typeReference, id});
   }

   @Override
   public void fabric_setLivingEntityBuilder(FabricEntityTypeImpl.Builder.Living<? extends LivingEntity> livingBuilder) {
      Objects.requireNonNull(livingBuilder, "Cannot set null living entity builder");
      this.livingBuilder = livingBuilder;
   }

   @Override
   public void fabric_setMobEntityBuilder(FabricEntityTypeImpl.Builder.Mob<? extends net.minecraft.world.entity.Mob> mobBuilder) {
      Objects.requireNonNull(mobBuilder, "Cannot set null mob entity builder");
      this.mobBuilder = mobBuilder;
   }
}
