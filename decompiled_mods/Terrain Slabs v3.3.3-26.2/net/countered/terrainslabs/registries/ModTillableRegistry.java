package net.countered.terrainslabs.registries;

import com.mojang.datafixers.util.Pair;
import dev.architectury.hooks.item.tool.HoeItemHooks;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ModTillableRegistry {
   private static final Map<Block, BlockState> tillablesMap = new HashMap<>(
      Map.of(
         (Block)ModBlocksRegistry.GRASS_SLAB.get(),
         ((Block)ModBlocksRegistry.FARMLAND_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.PATH_SLAB.get(),
         ((Block)ModBlocksRegistry.FARMLAND_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.DIRT_SLAB.get(),
         ((Block)ModBlocksRegistry.FARMLAND_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.COARSE_SLAB.get(),
         ((Block)ModBlocksRegistry.FARMLAND_SLAB.get()).defaultBlockState(),
         (Block)ModBlocksRegistry.ROOTED_DIRT_SLAB.get(),
         ((Block)ModBlocksRegistry.FARMLAND_SLAB.get()).defaultBlockState()
      )
   );

   public static void addTillable(Block input, BlockState tillable) {
      tillablesMap.put(input, tillable);
   }

   public static void registerTillables() {
      for (Entry<Block, BlockState> entry : tillablesMap.entrySet()) {
         try {
            HoeItemHooks.addTillable(entry.getKey(), ctx -> true, context -> {}, context -> entry.getValue());
         } catch (IllegalAccessError e) {
            addTillableReflection(entry.getKey(), entry.getValue());
         }
      }
   }

   private static void addTillableReflection(Block input, BlockState output) {
      try {
         Field field = HoeItem.class.getDeclaredField("TILLABLES");
         field.setAccessible(true);
         Map<Block, Pair<Predicate<UseOnContext>, Consumer<UseOnContext>>> tillables = (Map<Block, Pair<Predicate<UseOnContext>, Consumer<UseOnContext>>>)field.get(
            null
         );
         Pair<Predicate<UseOnContext>, Consumer<UseOnContext>> pair = new Pair((Predicate<UseOnContext>)ctx -> true, (Consumer<UseOnContext>)ctx -> {
            if (ctx.getLevel() != null && !ctx.getLevel().isClientSide()) {
               ctx.getLevel().setBlock(ctx.getClickedPos(), output, 11);
            }
         });
         tillables.put(input, pair);
      } catch (NoSuchFieldException | IllegalAccessException e) {
         throw new RuntimeException("Failed to register tillable block via reflection", e);
      }
   }
}
