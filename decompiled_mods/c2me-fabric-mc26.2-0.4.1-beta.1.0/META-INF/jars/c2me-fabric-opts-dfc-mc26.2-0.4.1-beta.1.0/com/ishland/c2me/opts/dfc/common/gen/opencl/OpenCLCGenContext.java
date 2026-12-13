package com.ishland.c2me.opts.dfc.common.gen.opencl;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CacheLikeNode;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.DensityFunctions.Spline.Coordinate;

public interface OpenCLCGenContext {
   String signature = "(const sample_int32_ctx_t ctx)";
   String filler = "nop();".repeat(200) + "\n";

   String nextMethodName();

   String nextMethodName(String var1);

   ValuesMethodDefD newMethod(AstNode var1);

   String getFillerOrNot();

   String callDelegate(ValuesMethodDefD var1);

   int allocGlobalDynamicData(Object var1);

   int allocGlobalConstData(byte[] var1, int var2);

   int allocGlobalConstDataObject(Object var1);

   int getGlobalDynamicDataOffset(Object var1);

   String getCachedSplineMethod(CubicSpline<Coordinate> var1, boolean var2);

   void cacheSplineMethod(CubicSpline<Coordinate> var1, String var2, boolean var3);

   int registerFlatCache(CacheLikeNode var1);

   int registerCache2d(CacheLikeNode var1);

   int registerInterpolator(CacheLikeNode var1);

   void appendRaw(String var1);
}
