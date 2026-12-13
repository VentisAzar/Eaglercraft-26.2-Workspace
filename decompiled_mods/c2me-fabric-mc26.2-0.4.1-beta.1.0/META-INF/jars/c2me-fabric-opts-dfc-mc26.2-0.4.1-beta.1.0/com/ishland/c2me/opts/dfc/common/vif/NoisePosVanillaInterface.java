package com.ishland.c2me.opts.dfc.common.vif;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import java.util.Objects;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;

public class NoisePosVanillaInterface implements FunctionContext {
   private final int x;
   private final int y;
   private final int z;
   private final EvalType type;

   public NoisePosVanillaInterface(int x, int y, int z, EvalType type) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.type = Objects.requireNonNull(type);
   }

   public int blockX() {
      return this.x;
   }

   public int blockY() {
      return this.y;
   }

   public int blockZ() {
      return this.z;
   }

   public EvalType getType() {
      return this.type;
   }
}
