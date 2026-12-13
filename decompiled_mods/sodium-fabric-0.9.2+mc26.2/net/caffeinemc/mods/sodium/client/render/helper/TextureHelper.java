package net.caffeinemc.mods.sodium.client.render.helper;

import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

public class TextureHelper {
   private static final float NORMALIZER = 0.0625F;
   public static final int BAKE_ROTATE_NONE = 0;
   public static final int BAKE_ROTATE_90 = 1;
   public static final int BAKE_ROTATE_180 = 2;
   public static final int BAKE_ROTATE_270 = 3;
   public static final int BAKE_LOCK_UV = 4;
   public static final int BAKE_FLIP_U = 8;
   public static final int BAKE_FLIP_V = 16;
   public static final int BAKE_NORMALIZED = 32;
   private static final TextureHelper.VertexModifier[] ROTATIONS = new TextureHelper.VertexModifier[]{
      null,
      (q, i) -> q.setUV(i, q.getTexV(i), 1.0F - q.getTexU(i)),
      (q, i) -> q.setUV(i, 1.0F - q.getTexU(i), 1.0F - q.getTexV(i)),
      (q, i) -> q.setUV(i, 1.0F - q.getTexV(i), q.getTexU(i))
   };
   private static final TextureHelper.VertexModifier[] UVLOCKERS = new TextureHelper.VertexModifier[6];

   private TextureHelper() {
   }

   public static void bakeSprite(MutableQuadViewImpl quad, TextureAtlasSprite sprite, int bakeFlags) {
      if (quad.getNominalFace() != null && (4 & bakeFlags) != 0) {
         applyModifier(quad, UVLOCKERS[quad.getNominalFace().get3DDataValue()]);
      } else if ((32 & bakeFlags) == 0) {
         applyModifier(quad, (q, i) -> q.setUV(i, q.getTexU(i) * 0.0625F, q.getTexV(i) * 0.0625F));
      }

      int rotation = bakeFlags & 3;
      if (rotation != 0) {
         applyModifier(quad, ROTATIONS[rotation]);
      }

      if ((8 & bakeFlags) != 0) {
         applyModifier(quad, (q, i) -> q.setUV(i, 1.0F - q.getTexU(i), q.getTexV(i)));
      }

      if ((16 & bakeFlags) != 0) {
         applyModifier(quad, (q, i) -> q.setUV(i, q.getTexU(i), 1.0F - q.getTexV(i)));
      }

      interpolate(quad, sprite);
   }

   private static void interpolate(MutableQuadViewImpl q, TextureAtlasSprite sprite) {
      float uMin = sprite.getU0();
      float uSpan = sprite.getU1() - uMin;
      float vMin = sprite.getV0();
      float vSpan = sprite.getV1() - vMin;

      for (int i = 0; i < 4; i++) {
         q.setUV(i, uMin + q.getTexU(i) * uSpan, vMin + q.getTexV(i) * vSpan);
      }
   }

   private static void applyModifier(MutableQuadViewImpl quad, TextureHelper.VertexModifier modifier) {
      for (int i = 0; i < 4; i++) {
         modifier.apply(quad, i);
      }
   }

   static {
      UVLOCKERS[Direction.EAST.get3DDataValue()] = (q, i) -> q.setUV(i, 1.0F - q.getZ(i), 1.0F - q.getY(i));
      UVLOCKERS[Direction.WEST.get3DDataValue()] = (q, i) -> q.setUV(i, q.getZ(i), 1.0F - q.getY(i));
      UVLOCKERS[Direction.NORTH.get3DDataValue()] = (q, i) -> q.setUV(i, 1.0F - q.getX(i), 1.0F - q.getY(i));
      UVLOCKERS[Direction.SOUTH.get3DDataValue()] = (q, i) -> q.setUV(i, q.getX(i), 1.0F - q.getY(i));
      UVLOCKERS[Direction.DOWN.get3DDataValue()] = (q, i) -> q.setUV(i, q.getX(i), 1.0F - q.getZ(i));
      UVLOCKERS[Direction.UP.get3DDataValue()] = (q, i) -> q.setUV(i, q.getX(i), q.getZ(i));
   }

   @FunctionalInterface
   private interface VertexModifier {
      void apply(MutableQuadViewImpl var1, int var2);
   }
}
