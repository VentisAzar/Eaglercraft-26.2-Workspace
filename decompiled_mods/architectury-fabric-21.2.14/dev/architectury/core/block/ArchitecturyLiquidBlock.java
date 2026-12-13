package dev.architectury.core.block;

import dev.architectury.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;

public class ArchitecturyLiquidBlock extends LiquidBlock {
   public ArchitecturyLiquidBlock(Supplier<? extends FlowingFluid> fluid, Properties properties) {
      super(checkPlatform(fluid).get(), properties);
   }

   private static <T> T checkPlatform(T obj) {
      if (Platform.isNeoForge()) {
         throw new IllegalStateException("This class should've been replaced on NeoForge!");
      } else {
         return obj;
      }
   }
}
