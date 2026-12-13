package com.ishland.c2me.opts.dfc.common.gen.jvm;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;

public interface CompiledEntry extends ISingleMethod, IMultiMethod {
   @Override
   double evalSingle(int var1, int var2, int var3, EvalType var4);

   @Override
   void evalMulti(double[] var1, int[] var2, int[] var3, int[] var4, EvalType var5, ArrayCache var6);

   CompiledEntry newInstance(Object[] var1);

   Object[] getArgs();
}
