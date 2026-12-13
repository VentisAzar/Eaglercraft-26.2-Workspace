package com.noxcrew.noxesium.core.fabric;

import com.noxcrew.noxesium.api.NoxesiumApi;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class NoxesiumMixinPlugin implements IMixinConfigPlugin {
   private static final String PREFIX = "com.noxcrew.noxesium.core.fabric.mixin.";
   private static final String SODIUM_PREFIX = "com.noxcrew.noxesium.core.fabric.mixin.sodium.";
   private boolean isUsingSodium;

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!mixinClassName.startsWith("com.noxcrew.noxesium.core.fabric.mixin.")) {
         NoxesiumApi.getLogger().error("Skipping mixin class {} as it's outside Noxesium's mixin package", mixinClassName);
         return false;
      } else {
         return mixinClassName.startsWith("com.noxcrew.noxesium.core.fabric.mixin.sodium.") ? this.isUsingSodium : true;
      }
   }

   public void onLoad(String mixinPackage) {
      this.isUsingSodium = FabricLoader.getInstance().isModLoaded("sodium");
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
