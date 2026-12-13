package biomesoplenty.block.entity;

import biomesoplenty.api.block.BOPBlockEntities;
import biomesoplenty.block.AnomalyBlock;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AnomalyBlockEntity extends BlockEntity {
   private long lastTime = -1L;
   private BlockState lastState = null;
   private static final int MAX_NUM_MODEL_STATES = 500;
   private static final Supplier<List<BlockState>> MODEL_STATES = Suppliers.memoize(
      () -> {
         ArrayList<Reference<Block>> allBlocks = BuiltInRegistries.BLOCK
            .listElements()
            .filter(
               b -> b.key().identifier().getNamespace().equals("minecraft") && ((Block)b.value()).defaultBlockState().getRenderShape() == RenderShape.MODEL
            )
            .collect(Collectors.toCollection(ArrayList::new));
         Collections.shuffle(allBlocks);
         List<BlockState> states = new ArrayList<>(500);
         RandomSource random = RandomSource.create();

         for (int i = 0; i < 500; i++) {
            Reference<Block> block = allBlocks.get(i % allBlocks.size());
            ImmutableList<BlockState> blockPossibleStates = ((Block)block.value()).getStateDefinition().getPossibleStates();
            states.add((BlockState)blockPossibleStates.get(random.nextInt(blockPossibleStates.size())));
         }

         return states;
      }
   );

   public AnomalyBlockEntity(BlockPos pos, BlockState state) {
      super(BOPBlockEntities.ANOMALY, pos, state);
   }

   public BlockState getRenderState() {
      Level level = this.getLevel();
      if (level == null) {
         return Blocks.AIR.defaultBlockState();
      }

      long time = level.getGameTime();
      if (this.lastTime == time && this.lastState != null) {
         return this.lastState;
      }

      RandomSource random = RandomSource.create(Mth.getSeed(this.getBlockPos()));
      BlockState state = this.getBlockState();
      List<BlockState> renderStates = MODEL_STATES.get();
      int index = random.nextInt(renderStates.size());
      switch ((AnomalyBlock.AnomalyType)state.getValue(AnomalyBlock.ANOMALY_TYPE)) {
         case VOLATILE:
            index *= (int)(time / 2L);
            break;
         case QUIRKY:
            index += (int)(time / 10L);
            break;
         case UNSTABLE:
            float slowWeight = 0.98F;
            int mode = (Mth.sign(Mth.sin((float)time / 20.0F) + 0.98F) + 1) / 2;
            if (mode > 0) {
               index += (int)(time / 100L);
            } else {
               index += (int)time;
            }
      }

      index = Mth.positiveModulo(index, renderStates.size());
      BlockState renderState = renderStates.stream().skip(index).findFirst().orElseThrow();
      this.lastState = renderState;
      this.lastTime = time;
      return renderState;
   }
}
