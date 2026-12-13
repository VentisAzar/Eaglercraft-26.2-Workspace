package biomesoplenty.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.sounds.AmbientDesertBlockSoundsPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SandBlockBOP extends ColoredFallingBlock {
   public SandBlockBOP(ColorRGBA dustColor, Properties properties) {
      super(dustColor, properties);
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      AmbientDesertBlockSoundsPlayer.playAmbientSandSounds(level, pos, random);
   }
}
