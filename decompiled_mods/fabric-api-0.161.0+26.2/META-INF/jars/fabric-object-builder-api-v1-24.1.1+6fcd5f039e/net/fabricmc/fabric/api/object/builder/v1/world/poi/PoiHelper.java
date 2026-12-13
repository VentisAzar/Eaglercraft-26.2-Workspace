package net.fabricmc.fabric.api.object.builder.v1.world.poi;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class PoiHelper {
   private PoiHelper() {
   }

   public static PoiType register(Identifier id, int ticketCount, int searchDistance, Block... blocks) {
      Builder<BlockState> builder = ImmutableSet.builder();

      for (Block block : blocks) {
         builder.addAll(block.getStateDefinition().getPossibleStates());
      }

      return register(id, ticketCount, searchDistance, builder.build());
   }

   public static PoiType register(Identifier id, int ticketCount, int searchDistance, Iterable<BlockState> blocks) {
      Builder<BlockState> builder = ImmutableSet.builder();
      return register(id, ticketCount, searchDistance, builder.addAll(blocks).build());
   }

   private static PoiType register(Identifier id, int ticketCount, int searchDistance, Set<BlockState> states) {
      return PoiTypes.register(
         BuiltInRegistries.POINT_OF_INTEREST_TYPE, ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id), states, ticketCount, searchDistance
      );
   }
}
