package net.fabricmc.fabric.mixin.client.rendering;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.fabricmc.fabric.impl.client.rendering.AtlasRegistryImpl;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AtlasManager.class)
class AtlasManagerMixin {
   @ModifyExpressionValue(
      method = "<init>",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/model/sprite/AtlasManager;KNOWN_ATLASES:Ljava/util/List;", opcode = 178)
   )
   private static List<AtlasConfig> addAtlases(List<AtlasConfig> original) {
      Builder<AtlasConfig> builder = ImmutableList.builder();
      builder.addAll(original);
      builder.addAll(AtlasRegistryImpl.finalizeConfigs());
      return builder.build();
   }
}
