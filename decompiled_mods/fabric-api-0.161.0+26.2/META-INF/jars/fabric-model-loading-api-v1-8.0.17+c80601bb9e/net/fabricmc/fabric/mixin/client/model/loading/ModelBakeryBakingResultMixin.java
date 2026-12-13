package net.fabricmc.fabric.mixin.client.model.loading;

import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.impl.client.model.loading.BakedModelsHooks;
import net.minecraft.client.resources.model.ModelBakery.BakingResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BakingResult.class)
abstract class ModelBakeryBakingResultMixin implements BakedModelsHooks {
   @Unique
   private @Nullable Map<ExtraModelKey<?>, ?> extraModels;

   @Override
   public @Nullable Map<ExtraModelKey<?>, ?> fabric_getExtraModels() {
      return this.extraModels;
   }

   @Override
   public void fabric_setExtraModels(@Nullable Map<ExtraModelKey<?>, ?> extraModels) {
      this.extraModels = extraModels;
   }
}
