package net.countered.terrainslabs.registries;

import dev.architectury.hooks.item.tool.ShovelItemHooks;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ModFlattenablesRegistry {
   private static final Map<Block, BlockState> flattenablesMap = new HashMap<>(
      Map.of(
         (Block)ModBlocksRegistry.DIRT_SLAB.get(),
         ((Block)ModBlocksRegistry.PATH_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.GRASS_SLAB.get(),
         ((Block)ModBlocksRegistry.PATH_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.PODZOL_SLAB.get(),
         ((Block)ModBlocksRegistry.PATH_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.MYCELIUM_SLAB.get(),
         ((Block)ModBlocksRegistry.PATH_SLAB.get()).defaultBlockState()
      )
   );

   public static void addFlattenable(Block input, BlockState flattened) {
      flattenablesMap.put(input, flattened);
   }

   public static void registerFlattenables() {
      for (Entry<Block, BlockState> entry : flattenablesMap.entrySet()) {
         try {
            ShovelItemHooks.addFlattenable(entry.getKey(), entry.getValue());
         } catch (IllegalAccessError e) {
            addFlattenableReflection(entry.getKey(), entry.getValue());
         }
      }
   }

   private static void addFlattenableReflection(Block input, BlockState output) {
      try {
         Field field = ShovelItem.class.getDeclaredField("FLATTENABLES");
         field.setAccessible(true);
         Map<Block, BlockState> flattenables = (Map<Block, BlockState>)field.get(null);
         flattenables.put(input, output);
      } catch (NoSuchFieldException | IllegalAccessException e) {
         throw new RuntimeException("Failed to register flattenable block via reflection", e);
      }
   }
}
