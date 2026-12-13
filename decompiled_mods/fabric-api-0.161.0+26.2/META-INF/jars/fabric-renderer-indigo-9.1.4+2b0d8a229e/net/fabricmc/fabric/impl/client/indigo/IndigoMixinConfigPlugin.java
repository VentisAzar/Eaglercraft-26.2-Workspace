package net.fabricmc.fabric.impl.client.indigo;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class IndigoMixinConfigPlugin implements IMixinConfigPlugin {
   private static final String JSON_KEY_DISABLE_INDIGO = "fabric-renderer-api-v1:contains_renderer";
   private static boolean needsLoad = true;
   private static boolean indigoApplicable = true;

   private static void loadIfNeeded() {
      if (needsLoad) {
         for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            ModMetadata meta = container.getMetadata();
            if (meta.containsCustomValue("fabric-renderer-api-v1:contains_renderer")) {
               indigoApplicable = false;
            }
         }

         needsLoad = false;
      }
   }

   static boolean shouldApplyIndigo() {
      loadIfNeeded();
      return indigoApplicable;
   }

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return shouldApplyIndigo();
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
