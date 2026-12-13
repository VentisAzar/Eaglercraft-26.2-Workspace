package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlockEntities;
import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.block.entity.AnomalyBlockEntity;
import glitchcore.util.BlockHelper;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;

public class ModBlockEntities {
   public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> func) {
      BlockHelper.addBlockEntityBlocks(
         BlockEntityTypes.SIGN,
         new Block[]{
            BOPBlocks.ORIGIN_OAK_SIGN,
            BOPBlocks.FIR_SIGN,
            BOPBlocks.PINE_SIGN,
            BOPBlocks.MAPLE_SIGN,
            BOPBlocks.REDWOOD_SIGN,
            BOPBlocks.MAHOGANY_SIGN,
            BOPBlocks.JACARANDA_SIGN,
            BOPBlocks.PALM_SIGN,
            BOPBlocks.WILLOW_SIGN,
            BOPBlocks.DEAD_SIGN,
            BOPBlocks.MAGIC_SIGN,
            BOPBlocks.UMBRAN_SIGN,
            BOPBlocks.HELLBARK_SIGN,
            BOPBlocks.EMPYREAL_SIGN,
            BOPBlocks.ORIGIN_OAK_WALL_SIGN,
            BOPBlocks.FIR_WALL_SIGN,
            BOPBlocks.PINE_WALL_SIGN,
            BOPBlocks.MAPLE_WALL_SIGN,
            BOPBlocks.REDWOOD_WALL_SIGN,
            BOPBlocks.MAHOGANY_WALL_SIGN,
            BOPBlocks.JACARANDA_WALL_SIGN,
            BOPBlocks.PALM_WALL_SIGN,
            BOPBlocks.WILLOW_WALL_SIGN,
            BOPBlocks.DEAD_WALL_SIGN,
            BOPBlocks.MAGIC_WALL_SIGN,
            BOPBlocks.UMBRAN_WALL_SIGN,
            BOPBlocks.HELLBARK_WALL_SIGN,
            BOPBlocks.EMPYREAL_WALL_SIGN
         }
      );
      BlockHelper.addBlockEntityBlocks(
         BlockEntityTypes.HANGING_SIGN,
         new Block[]{
            BOPBlocks.ORIGIN_OAK_HANGING_SIGN,
            BOPBlocks.FIR_HANGING_SIGN,
            BOPBlocks.PINE_HANGING_SIGN,
            BOPBlocks.MAPLE_HANGING_SIGN,
            BOPBlocks.REDWOOD_HANGING_SIGN,
            BOPBlocks.MAHOGANY_HANGING_SIGN,
            BOPBlocks.JACARANDA_HANGING_SIGN,
            BOPBlocks.PALM_HANGING_SIGN,
            BOPBlocks.WILLOW_HANGING_SIGN,
            BOPBlocks.DEAD_HANGING_SIGN,
            BOPBlocks.MAGIC_HANGING_SIGN,
            BOPBlocks.UMBRAN_HANGING_SIGN,
            BOPBlocks.HELLBARK_HANGING_SIGN,
            BOPBlocks.EMPYREAL_HANGING_SIGN,
            BOPBlocks.ORIGIN_OAK_WALL_HANGING_SIGN,
            BOPBlocks.FIR_WALL_HANGING_SIGN,
            BOPBlocks.PINE_WALL_HANGING_SIGN,
            BOPBlocks.MAPLE_WALL_HANGING_SIGN,
            BOPBlocks.REDWOOD_WALL_HANGING_SIGN,
            BOPBlocks.MAHOGANY_WALL_HANGING_SIGN,
            BOPBlocks.JACARANDA_WALL_HANGING_SIGN,
            BOPBlocks.PALM_WALL_HANGING_SIGN,
            BOPBlocks.WILLOW_WALL_HANGING_SIGN,
            BOPBlocks.DEAD_WALL_HANGING_SIGN,
            BOPBlocks.MAGIC_WALL_HANGING_SIGN,
            BOPBlocks.UMBRAN_WALL_HANGING_SIGN,
            BOPBlocks.HELLBARK_WALL_HANGING_SIGN,
            BOPBlocks.EMPYREAL_WALL_HANGING_SIGN
         }
      );
      BOPBlockEntities.ANOMALY = register(func, "anomaly", AnomalyBlockEntity::new, Set.of(BOPBlocks.ANOMALY));
      BlockHelper.addBlockEntityBlocks(
         BlockEntityTypes.SHELF,
         new Block[]{
            BOPBlocks.ORIGIN_OAK_SHELF,
            BOPBlocks.FIR_SHELF,
            BOPBlocks.PINE_SHELF,
            BOPBlocks.MAPLE_SHELF,
            BOPBlocks.REDWOOD_SHELF,
            BOPBlocks.MAHOGANY_SHELF,
            BOPBlocks.JACARANDA_SHELF,
            BOPBlocks.PALM_SHELF,
            BOPBlocks.WILLOW_SHELF,
            BOPBlocks.DEAD_SHELF,
            BOPBlocks.MAGIC_SHELF,
            BOPBlocks.UMBRAN_SHELF,
            BOPBlocks.HELLBARK_SHELF,
            BOPBlocks.EMPYREAL_SHELF
         }
      );
   }

   private static <T extends BlockEntity> BlockEntityType<?> register(
      BiConsumer<Identifier, BlockEntityType<?>> func, String name, BlockEntitySupplier<T> supplier, Set<Block> blocks
   ) {
      BlockEntityType type = new BlockEntityType(supplier, blocks);
      func.accept(Identifier.fromNamespaceAndPath("biomesoplenty", name), type);
      return type;
   }
}
