package com.seibel.distanthorizons.neoforge.mixins;

import com.seibel.distanthorizons.common.commonMixins.AbstractDhMixinPlugin;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class NeoforgeMixinPlugin extends AbstractDhMixinPlugin implements IMixinConfigPlugin {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!this.isNeoforge()) {
         LOGGER.debug("Skipping DH mixin [" + mixinClassName + "] -> [" + targetClassName + "] due to neoforge not being loaded.");
         return false;
      } else {
         return this.shouldApplyDhMixin(targetClassName, mixinClassName);
      }
   }

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
