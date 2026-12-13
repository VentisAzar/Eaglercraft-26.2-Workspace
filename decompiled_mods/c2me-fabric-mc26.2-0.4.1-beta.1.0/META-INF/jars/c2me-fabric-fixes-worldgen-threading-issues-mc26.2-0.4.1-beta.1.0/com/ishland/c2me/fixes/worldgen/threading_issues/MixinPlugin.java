package com.ishland.c2me.fixes.worldgen.threading_issues;

import com.ishland.c2me.base.common.ModuleMixinPlugin;
import com.ishland.c2me.fixes.worldgen.threading_issues.asm.ASMTransformerMakeVolatile;
import com.ishland.c2me.fixes.worldgen.threading_issues.common.debug.SMAPPool;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;

public class MixinPlugin extends ModuleMixinPlugin {
   public void onLoad(String mixinPackage) {
      super.onLoad(mixinPackage);
      if (MixinEnvironment.getCurrentEnvironment().getActiveTransformer() instanceof IMixinTransformer transformer
         && transformer.getExtensions() instanceof Extensions extensions) {
         extensions.add(new IExtension() {
            public boolean checkActive(MixinEnvironment environment) {
               return true;
            }

            public void preApply(ITargetClassContext context) {
            }

            public void postApply(ITargetClassContext context) {
            }

            public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
               SMAPPool.put(name, classNode);
            }
         });
      } else {
         System.err.println("Failed to initialize SMAP parser for safe world random access, mod information for mixin injected methods will not be available");
      }
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      ASMTransformerMakeVolatile.transform(targetClass);
   }
}
