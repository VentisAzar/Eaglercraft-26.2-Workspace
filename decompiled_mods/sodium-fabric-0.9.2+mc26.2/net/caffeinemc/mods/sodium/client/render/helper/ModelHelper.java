package net.caffeinemc.mods.sodium.client.render.helper;

import java.util.Arrays;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public final class ModelHelper {
   private static final Direction[] FACES = Arrays.copyOf(Direction.values(), 7);
   public static final int NULL_FACE_ID = 6;

   private ModelHelper() {
   }

   public static int toFaceIndex(@Nullable Direction face) {
      return face == null ? 6 : face.get3DDataValue();
   }

   public static @Nullable Direction faceFromIndex(int faceIndex) {
      return FACES[faceIndex];
   }
}
