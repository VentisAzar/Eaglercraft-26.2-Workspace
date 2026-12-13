package biomesoplenty.worldgen.carver;

import biomesoplenty.api.block.BOPBlocks;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.carver.CaveCarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CaveWorldCarver;

public class OriginCaveWorldCarver extends CaveWorldCarver {
   protected Set<Block> replaceableBlocks = ImmutableSet.of(
      BOPBlocks.ORIGIN_GRASS_BLOCK,
      Blocks.STONE,
      Blocks.GRANITE,
      Blocks.DIORITE,
      Blocks.ANDESITE,
      Blocks.DIRT,
      new Block[]{
         Blocks.COARSE_DIRT,
         Blocks.PODZOL,
         Blocks.GRASS_BLOCK,
         Blocks.TERRACOTTA,
         (Block)Blocks.DYED_TERRACOTTA.white(),
         (Block)Blocks.DYED_TERRACOTTA.orange(),
         (Block)Blocks.DYED_TERRACOTTA.magenta(),
         (Block)Blocks.DYED_TERRACOTTA.lightBlue(),
         (Block)Blocks.DYED_TERRACOTTA.yellow(),
         (Block)Blocks.DYED_TERRACOTTA.lime(),
         (Block)Blocks.DYED_TERRACOTTA.pink(),
         (Block)Blocks.DYED_TERRACOTTA.gray(),
         (Block)Blocks.DYED_TERRACOTTA.lightGray(),
         (Block)Blocks.DYED_TERRACOTTA.cyan(),
         (Block)Blocks.DYED_TERRACOTTA.purple(),
         (Block)Blocks.DYED_TERRACOTTA.blue(),
         (Block)Blocks.DYED_TERRACOTTA.brown(),
         (Block)Blocks.DYED_TERRACOTTA.green(),
         (Block)Blocks.DYED_TERRACOTTA.red(),
         (Block)Blocks.DYED_TERRACOTTA.black(),
         Blocks.SANDSTONE,
         Blocks.RED_SANDSTONE,
         Blocks.MYCELIUM,
         Blocks.SNOW,
         Blocks.PACKED_ICE
      }
   );

   public OriginCaveWorldCarver(Codec<CaveCarverConfiguration> p_i231917_1_) {
      super(p_i231917_1_);
   }

   protected boolean canReplaceBlock(CaveCarverConfiguration configuration, BlockState state) {
      return this.replaceableBlocks.contains(state.getBlock());
   }
}
