package dev.tr7zw.entityculling.provider;

import dev.tr7zw.entityculling.util.ECUtil;
import dev.tr7zw.entityculling.versionless.occlusionculling.provider.DataProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DirectProvider implements DataProvider {
   private final Minecraft client = Minecraft.getInstance();
   private ClientLevel world = null;
   private final MutableBlockPos pos = new MutableBlockPos();

   @Override
   public boolean prepareChunk(int chunkX, int chunkY, int chunkZ) {
      this.world = this.client.level;
      return this.world != null;
   }

   @Override
   public boolean isOpaqueFullCube(int x, int y, int z) {
      BlockState state = this.world.getBlockState(this.pos.set(x, y, z));
      return ECUtil.isOpaqueFullCube(state);
   }

   @Override
   public void postRun() {
      this.world = null;
   }
}
