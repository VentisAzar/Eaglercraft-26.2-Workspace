package biomesoplenty.block;

import biomesoplenty.block.entity.AnomalyBlockEntity;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AnomalyBlock extends BaseEntityBlock {
   public static final EnumProperty<AnomalyBlock.AnomalyType> ANOMALY_TYPE = EnumProperty.create("type", AnomalyBlock.AnomalyType.class);
   public static final MapCodec<AnomalyBlock> CODEC = simpleCodec(AnomalyBlock::new);

   public AnomalyBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(ANOMALY_TYPE, AnomalyBlock.AnomalyType.STABLE));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext p_49479_) {
      return (BlockState)this.defaultBlockState().setValue(ANOMALY_TYPE, switch (p_49479_.getLevel().getRandom().nextInt(4)) {
         default -> AnomalyBlock.AnomalyType.VOLATILE;
         case 1 -> AnomalyBlock.AnomalyType.QUIRKY;
         case 2 -> AnomalyBlock.AnomalyType.UNSTABLE;
         case 3 -> AnomalyBlock.AnomalyType.STABLE;
      });
   }

   public boolean propagatesSkylightDown(BlockState state) {
      return state.getValue(ANOMALY_TYPE) != AnomalyBlock.AnomalyType.STABLE;
   }

   public RenderShape getRenderShape(BlockState state) {
      return state.getValue(ANOMALY_TYPE) == AnomalyBlock.AnomalyType.STABLE ? RenderShape.MODEL : RenderShape.INVISIBLE;
   }

   public VoxelShape getOcclusionShape(BlockState state) {
      return state.getValue(ANOMALY_TYPE) == AnomalyBlock.AnomalyType.STABLE ? Shapes.block() : Shapes.empty();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{ANOMALY_TYPE});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new AnomalyBlockEntity(pos, state);
   }

   public enum AnomalyType implements StringRepresentable {
      VOLATILE("volatile"),
      QUIRKY("quirky"),
      UNSTABLE("unstable"),
      STABLE("stable");

      private final String name;

      AnomalyType(String $$0) {
         this.name = $$0;
      }

      @Override
      public String toString() {
         return this.name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
