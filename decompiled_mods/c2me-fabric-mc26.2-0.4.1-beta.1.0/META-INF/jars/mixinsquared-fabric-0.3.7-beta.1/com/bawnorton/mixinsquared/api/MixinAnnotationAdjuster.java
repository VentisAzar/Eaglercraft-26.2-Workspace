package com.bawnorton.mixinsquared.api;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.tree.MethodNode;

public interface MixinAnnotationAdjuster {
   @Nullable
   AdjustableAnnotationNode adjust(List<String> var1, String var2, MethodNode var3, AdjustableAnnotationNode var4);
}
