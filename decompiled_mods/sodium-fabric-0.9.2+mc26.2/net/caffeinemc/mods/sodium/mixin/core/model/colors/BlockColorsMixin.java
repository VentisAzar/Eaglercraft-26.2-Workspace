package net.caffeinemc.mods.sodium.mixin.core.model.colors;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMaps;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import it.unimi.dsi.fastutil.objects.ReferenceSets;
import java.util.List;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.model.color.interop.BlockColorsExtension;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockColors.class)
public class BlockColorsMixin implements BlockColorsExtension {
   @Unique
   private final Reference2ReferenceMap<Block, BlockTintSource[]> blocksToColor = new Reference2ReferenceOpenHashMap();
   @Unique
   private final ReferenceSet<Block> overridenBlocks = new ReferenceOpenHashSet();

   @Inject(method = "register", at = @At("HEAD"))
   private void preRegisterColorProvider(List<BlockTintSource> layers, Block[] blocks, CallbackInfo ci) {
      for (Block block : blocks) {
         if (this.blocksToColor.put(block, layers.toArray(BlockTintSource[]::new)) != null) {
            this.overridenBlocks.add(block);
            SodiumClientMod.logger()
               .info("Block {} had its color provider replaced with {} and will not use per-vertex coloring", BuiltInRegistries.BLOCK.getKey(block), layers);
         }
      }
   }

   @Override
   public Reference2ReferenceMap<Block, BlockTintSource[]> sodium$getProviders() {
      return Reference2ReferenceMaps.unmodifiable(this.blocksToColor);
   }

   @Override
   public ReferenceSet<Block> sodium$getOverridenVanillaBlocks() {
      return ReferenceSets.unmodifiable(this.overridenBlocks);
   }
}
