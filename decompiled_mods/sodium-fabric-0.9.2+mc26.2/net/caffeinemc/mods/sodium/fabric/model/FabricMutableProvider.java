package net.caffeinemc.mods.sodium.fabric.model;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.color.ColorProvider;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class FabricMutableProvider implements ColorProvider<BlockState> {
   private final IntList list = new IntArrayList();
   private final MutableBlockPos pos = new MutableBlockPos();
   private BlockState state;
   private LevelSlice slice;

   public void getColors(LevelSlice slice, BlockPos pos, MutableBlockPos scratchPos, BlockState state, ModelQuadView quad, int[] output, boolean smooth) {
      int tintIndex = quad.getTintIndex();
      BlockTintsFactory factory = BlockColorRegistry.getFactory(state);
      if (factory == null) {
         Arrays.fill(output, -1);
      } else {
         if (this.slice != slice || this.state != state || !this.pos.equals(pos)) {
            this.pos.set(pos);
            this.slice = slice;
            this.state = state;
            this.list.clear();
            factory.collect(state, slice, pos, this.list);
         }

         if (tintIndex >= 0 && tintIndex < this.list.size()) {
            Arrays.fill(output, this.list.getInt(tintIndex));
         } else {
            Arrays.fill(output, -1);
         }
      }
   }
}
