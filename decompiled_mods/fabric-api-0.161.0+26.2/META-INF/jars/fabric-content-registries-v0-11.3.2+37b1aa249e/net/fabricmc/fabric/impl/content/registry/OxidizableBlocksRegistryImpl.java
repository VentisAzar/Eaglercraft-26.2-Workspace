package net.fabricmc.fabric.impl.content.registry;

import com.google.common.collect.BiMap;
import java.util.Objects;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperCollection;

public final class OxidizableBlocksRegistryImpl {
   private OxidizableBlocksRegistryImpl() {
   }

   public static void registerNextStage(Block from, Block to) {
      Objects.requireNonNull(from, "Oxidizable block cannot be null!");
      Objects.requireNonNull(to, "Oxidizable block cannot be null!");
      ((BiMap)WeatheringCopper.NEXT_BY_BLOCK.get()).put(from, to);
      refreshRandomTickCache(from);
      refreshRandomTickCache(to);
   }

   public static void registerWaxable(Block unwaxed, Block waxed) {
      Objects.requireNonNull(unwaxed, "Unwaxed block cannot be null!");
      Objects.requireNonNull(waxed, "Waxed block cannot be null!");
      ((BiMap)HoneycombItem.WAXABLES.get()).put(unwaxed, waxed);
   }

   public static void registerWeatheringCopperBlocks(WeatheringCopperCollection<Block> copperBlocks) {
      Objects.requireNonNull(copperBlocks, "copperBlocks cannot be null!");
      copperBlocks.weathering().progressMapping(OxidizableBlocksRegistryImpl::registerNextStage);
      copperBlocks.zipUnwaxedWaxed(OxidizableBlocksRegistryImpl::registerWaxable);
   }

   private static void refreshRandomTickCache(Block block) {
      block.getStateDefinition()
         .getPossibleStates()
         .forEach(state -> ((OxidizableBlocksRegistryImpl.RandomTickCacheRefresher)state).fabric_api$refreshRandomTickCache());
   }

   public interface RandomTickCacheRefresher {
      void fabric_api$refreshRandomTickCache();
   }
}
