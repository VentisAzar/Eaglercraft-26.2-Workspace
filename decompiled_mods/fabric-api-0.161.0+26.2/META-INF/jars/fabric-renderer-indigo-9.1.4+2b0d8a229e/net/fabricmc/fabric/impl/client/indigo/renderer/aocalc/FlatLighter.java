package net.fabricmc.fabric.impl.client.indigo.renderer.aocalc;

import net.fabricmc.fabric.impl.client.indigo.Indigo;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.MutableQuadViewImpl;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.QuadViewImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter.Cache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3fc;

public class FlatLighter {
   private final MutableBlockPos scratchPos = new MutableBlockPos();
   private final Cache lightCache;

   public FlatLighter(Cache lightCache) {
      this.lightCache = lightCache;
   }

   public void applyDirectionalBrightness(CardinalLighting cardinalLighting, MutableQuadViewImpl quad, boolean vanillaShade) {
      if (!quad.diffuseShade()) {
         float directionalBrightness = cardinalLighting.up();
         if (directionalBrightness != 1.0F) {
            for (int i = 0; i < 4; i++) {
               quad.color(i, ARGB.scaleRGB(quad.color(i), directionalBrightness));
            }
         }
      } else if ((Indigo.AMBIENT_OCCLUSION_MODE != AoConfig.HYBRID || vanillaShade) && Indigo.AMBIENT_OCCLUSION_MODE != AoConfig.ENHANCED) {
         float directionalBrightness = cardinalLighting.byFace(quad.lightFace());
         if (directionalBrightness != 1.0F) {
            for (int i = 0; i < 4; i++) {
               quad.color(i, ARGB.scaleRGB(quad.color(i), directionalBrightness));
            }
         }
      } else if (quad.hasAllVertexNormals()) {
         for (int i = 0; i < 4; i++) {
            float directionalBrightness = normalShade(cardinalLighting, quad.normalX(i), quad.normalY(i), quad.normalZ(i));
            quad.color(i, ARGB.scaleRGB(quad.color(i), directionalBrightness));
         }
      } else {
         float directionalBrightness;
         if ((quad.geometryFlags() & 2) != 0) {
            directionalBrightness = cardinalLighting.byFace(quad.lightFace());
         } else {
            Vector3fc faceNormal = quad.faceNormal();
            directionalBrightness = normalShade(cardinalLighting, faceNormal.x(), faceNormal.y(), faceNormal.z());
         }

         if (quad.hasVertexNormals()) {
            for (int i = 0; i < 4; i++) {
               float shade;
               if (quad.hasNormal(i)) {
                  shade = normalShade(cardinalLighting, quad.normalX(i), quad.normalY(i), quad.normalZ(i));
               } else {
                  shade = directionalBrightness;
               }

               quad.color(i, ARGB.scaleRGB(quad.color(i), shade));
            }
         } else if (directionalBrightness != 1.0F) {
            for (int i = 0; i < 4; i++) {
               quad.color(i, ARGB.scaleRGB(quad.color(i), directionalBrightness));
            }
         }
      }
   }

   private static float normalShade(CardinalLighting cardinalLighting, float normalX, float normalY, float normalZ) {
      float sum = 0.0F;
      float div = 0.0F;
      if (normalX > 0.0F) {
         sum += normalX * cardinalLighting.byFace(Direction.EAST);
         div += normalX;
      } else if (normalX < 0.0F) {
         sum += -normalX * cardinalLighting.byFace(Direction.WEST);
         div -= normalX;
      }

      if (normalY > 0.0F) {
         sum += normalY * cardinalLighting.byFace(Direction.UP);
         div += normalY;
      } else if (normalY < 0.0F) {
         sum += -normalY * cardinalLighting.byFace(Direction.DOWN);
         div -= normalY;
      }

      if (normalZ > 0.0F) {
         sum += normalZ * cardinalLighting.byFace(Direction.SOUTH);
         div += normalZ;
      } else if (normalZ < 0.0F) {
         sum += -normalZ * cardinalLighting.byFace(Direction.NORTH);
         div -= normalZ;
      }

      return sum / div;
   }

   public int light(BlockAndTintGetter level, BlockState state, BlockPos pos, QuadViewImpl quad) {
      this.scratchPos.set(pos);
      if (quad.cullFace() != null) {
         this.scratchPos.move(quad.cullFace());
      } else {
         int flags = quad.geometryFlags();
         if ((flags & 4) != 0 || (flags & 2) != 0 && state.isCollisionShapeFullBlock(level, pos)) {
            this.scratchPos.move(quad.lightFace());
         }
      }

      return this.lightCache.getLightCoords(state, level, this.scratchPos);
   }
}
