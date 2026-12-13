package net.fabricmc.fabric.mixin.dimension;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.Products.P1;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Optional;
import net.fabricmc.fabric.impl.dimension.FailSoftMapCodec;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldDimensions.Complete;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldDimensions.class)
public class WorldDimensionsMixin {
   @Unique
   private static final ScopedValue<Registry<LevelStem>> REGISTRY = ScopedValue.newInstance();

   @Redirect(
      method = "lambda$static$0",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder$Instance;group(Lcom/mojang/datafixers/kinds/App;)Lcom/mojang/datafixers/Products$P1;"
      )
   )
   private static P1 useFailSoftMap(Instance instance, App app) {
      return instance.group(
         new FailSoftMapCodec(ResourceKey.codec(Registries.LEVEL_STEM), LevelStem.CODEC).fieldOf("dimensions").forGetter(WorldDimensions::dimensions)
      );
   }

   @WrapMethod(method = "bake")
   private Complete wrapBakeToProvideContext(Registry<LevelStem> baseDimensions, Operation<Complete> original) {
      return ScopedValue.where(REGISTRY, baseDimensions).call(() -> (Complete)original.call(new Object[]{baseDimensions}));
   }

   @Inject(method = "checkStability", at = @At("HEAD"), cancellable = true)
   private static void betterModdedStabilityCheck(ResourceKey<LevelStem> key, LevelStem dimension, CallbackInfoReturnable<Lifecycle> cir) {
      if (!key.identifier().getNamespace().equals("minecraft") && REGISTRY.isBound()) {
         Optional<RegistrationInfo> registrationInfo = REGISTRY.get().registrationInfo(key);
         if (!registrationInfo.isEmpty() && !registrationInfo.get().knownPackInfo().isEmpty()) {
            cir.setReturnValue(registrationInfo.get().lifecycle());
         }
      }
   }
}
