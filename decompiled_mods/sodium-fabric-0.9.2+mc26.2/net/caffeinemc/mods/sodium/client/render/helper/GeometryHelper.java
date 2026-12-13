package net.caffeinemc.mods.sodium.client.render.helper;

import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.model.QuadViewImpl;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import org.joml.Vector3fc;

public abstract class GeometryHelper {
   public static final int FLAG_BIT_COUNT = 3;

   private GeometryHelper() {
   }

   public static boolean isQuadParallelToFace(Direction face, QuadViewImpl quad) {
      int i = face.getAxis().ordinal();
      float val = quad.posByIndex(0, i);
      return Mth.equal(val, quad.posByIndex(1, i)) && Mth.equal(val, quad.posByIndex(2, i)) && Mth.equal(val, quad.posByIndex(3, i));
   }

   public static Direction lightFace(ModelQuadView quad) {
      float normalX = NormI8.unpackX(quad.getFaceNormal());
      float normalY = NormI8.unpackY(quad.getFaceNormal());
      float normalZ = NormI8.unpackZ(quad.getFaceNormal());

      return switch (longestAxis(normalX, normalY, normalZ)) {
         case X -> normalX > 0.0F ? Direction.EAST : Direction.WEST;
         case Y -> normalY > 0.0F ? Direction.UP : Direction.DOWN;
         case Z -> normalZ > 0.0F ? Direction.SOUTH : Direction.NORTH;
         default -> Direction.UP;
      };
   }

   public static Axis longestAxis(Vector3fc vec) {
      return longestAxis(vec.x(), vec.y(), vec.z());
   }

   public static Axis longestAxis(float normalX, float normalY, float normalZ) {
      Axis result = Axis.Y;
      float longest = Math.abs(normalY);
      float a = Math.abs(normalX);
      if (a > longest) {
         result = Axis.X;
         longest = a;
      }

      return Math.abs(normalZ) > longest ? Axis.Z : result;
   }
}
