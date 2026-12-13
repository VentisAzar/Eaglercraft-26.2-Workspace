package net.caffeinemc.mods.sodium.client.model.light.flat;

import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.light.LightPipeline;
import net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.services.PlatformBlockAccess;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;

public class FlatLightPipeline implements LightPipeline {
   protected final LightDataAccess lightCache;

   public FlatLightPipeline(LightDataAccess lightCache) {
      this.lightCache = lightCache;
   }

   @Override
   public void calculate(ModelQuadView quad, BlockPos pos, QuadLightData out, Direction cullFace, Direction lightFace, boolean shade, boolean enhanced) {
      int lightmap;
      if (cullFace != null) {
         lightmap = this.getOffsetLightmap(pos, cullFace);
         Arrays.fill(out.br, this.getShade(this.lightCache.getLevel(), lightFace, shade));
      } else {
         int flags = quad.getFlags();
         if ((flags & 4) == 0 && ((flags & 2) == 0 || !LightDataAccess.unpackFC(this.lightCache.get(pos)))) {
            lightmap = LightDataAccess.getEmissiveLightmap(this.lightCache.get(pos));
            Arrays.fill(
               out.br,
               enhanced
                  ? PlatformBlockAccess.getInstance().getNormalVectorShade(quad, this.lightCache.getLevel(), shade)
                  : this.getShade(this.lightCache.getLevel(), lightFace, shade)
            );
         } else {
            lightmap = this.getOffsetLightmap(pos, lightFace);
            Arrays.fill(out.br, this.getShade(this.lightCache.getLevel(), lightFace, shade));
         }
      }

      Arrays.fill(out.lm, lightmap);
   }

   float getShade(BlockAndTintGetter level, Direction lightFace, boolean shade) {
      return shade ? level.cardinalLighting().byFace(lightFace) : level.cardinalLighting().up();
   }

   private int getOffsetLightmap(BlockPos pos, Direction face) {
      int word = this.lightCache.get(pos);
      if (LightDataAccess.unpackEM(word)) {
         return 15728880;
      }

      int adjWord = this.lightCache.get(pos, face);
      return LightCoordsUtil.pack(Math.max(LightDataAccess.unpackBL(adjWord), LightDataAccess.unpackLU(word)), LightDataAccess.unpackSL(adjWord));
   }
}
