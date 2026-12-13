package net.fabricmc.fabric.mixin.content.registry;

import java.util.function.BiConsumer;
import net.fabricmc.fabric.impl.content.registry.DecoratedPotPatternRegistryImpl;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecoratedPotPatterns.class)
public class DecoratedPotPatternsMixin {
   @Inject(method = "itemToPatternMappings", at = @At("RETURN"))
   private static void makeItemToPatternMappingsMutable(BiConsumer<ResourceKey<Item>, ResourceKey<DecoratedPotPattern>> itemToPattern, CallbackInfo ci) {
      DecoratedPotPatternRegistryImpl.apply(itemToPattern);
   }
}
