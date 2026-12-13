package net.fabricmc.fabric.api.registry;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LandPathTypeRegistry {
   private static final Logger LOGGER = LoggerFactory.getLogger(LandPathTypeRegistry.class);
   private static final Map<Block, LandPathTypeRegistry.PathTypeProvider> PATH_TYPES = new IdentityHashMap<>();

   private LandPathTypeRegistry() {
   }

   public static void register(Block block, @Nullable PathType pathType, @Nullable PathType pathTypeIfNeighbor) {
      Objects.requireNonNull(block, "Block cannot be null!");
      register(block, (state, neighbor) -> neighbor ? pathTypeIfNeighbor : pathType);
   }

   public static void register(Block block, LandPathTypeRegistry.StaticPathTypeProvider provider) {
      Objects.requireNonNull(block, "Block cannot be null!");
      Objects.requireNonNull(provider, "StaticPathTypeProvider cannot be null!");
      LandPathTypeRegistry.PathTypeProvider old = PATH_TYPES.put(block, provider);
      if (old != null) {
         LOGGER.debug("Replaced PathType provider for the block {}", block);
      }
   }

   public static void registerDynamic(Block block, LandPathTypeRegistry.DynamicPathTypeProvider provider) {
      Objects.requireNonNull(block, "Block cannot be null!");
      Objects.requireNonNull(provider, "DynamicPathTypeProvider cannot be null!");
      LandPathTypeRegistry.PathTypeProvider old = PATH_TYPES.put(block, provider);
      if (old != null) {
         LOGGER.debug("Replaced PathType provider for the block {}", block);
      }
   }

   public static @Nullable PathType getPathType(BlockState state, BlockGetter level, BlockPos pos, boolean neighbor) {
      Objects.requireNonNull(state, "BlockState cannot be null!");
      Objects.requireNonNull(level, "BlockGetter cannot be null!");
      Objects.requireNonNull(pos, "BlockPos cannot be null!");
      LandPathTypeRegistry.PathTypeProvider provider = getPathTypeProvider(state.getBlock());
      if (provider == null) {
         return null;
      } else {
         return provider instanceof LandPathTypeRegistry.DynamicPathTypeProvider
            ? ((LandPathTypeRegistry.DynamicPathTypeProvider)provider).getPathType(state, level, pos, neighbor)
            : ((LandPathTypeRegistry.StaticPathTypeProvider)provider).getPathType(state, neighbor);
      }
   }

   public static LandPathTypeRegistry.@Nullable PathTypeProvider getPathTypeProvider(Block block) {
      Objects.requireNonNull(block, "Block cannot be null!");
      return PATH_TYPES.get(block);
   }

   @FunctionalInterface
   public non-sealed interface DynamicPathTypeProvider extends LandPathTypeRegistry.PathTypeProvider {
      @Nullable PathType getPathType(BlockState var1, BlockGetter var2, BlockPos var3, boolean var4);
   }

   public sealed interface PathTypeProvider permits LandPathTypeRegistry.StaticPathTypeProvider, LandPathTypeRegistry.DynamicPathTypeProvider {
   }

   @FunctionalInterface
   public non-sealed interface StaticPathTypeProvider extends LandPathTypeRegistry.PathTypeProvider {
      @Nullable PathType getPathType(BlockState var1, boolean var2);
   }
}
