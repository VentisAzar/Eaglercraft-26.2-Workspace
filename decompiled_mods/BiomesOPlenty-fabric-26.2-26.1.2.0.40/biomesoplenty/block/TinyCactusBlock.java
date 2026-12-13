package biomesoplenty.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TinyCactusBlock extends VegetationBlockBOP {
   public static final MapCodec<TinyCactusBlock> CODEC = simpleCodec(TinyCactusBlock::new);
   protected static final VoxelShape NORMAL = Block.box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0);

   public TinyCactusBlock(Properties properties) {
      super(properties);
   }

   public MapCodec<TinyCactusBlock> codec() {
      return CODEC;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      return NORMAL;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      BlockState groundState = worldIn.getBlockState(pos.below());
      return groundState.is(BlockTags.SUPPORTS_VEGETATION) || groundState.is(BlockTags.SAND);
   }

   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean b) {
      if (entity instanceof Player playerEntity) {
         playerEntity.hurt(entity.damageSources().cactus(), 1.0F);
      }
   }
}
