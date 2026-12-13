package ru.vidtu.ksyxis.platform;

import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.MixinService;

public final class KPlugin implements IMixinConfigPlugin {
   public static final Marker MARKER = null;
   private static final Logger LOGGER = null;
   private final IClassBytecodeProvider provider = MixinService.getService().getBytecodeProvider();
   private final boolean skipCode = IClassBytecodeProvider.class.getMethods().length >= 3;
   private final boolean runTransformers;

   public KPlugin() {
      String providerClass = this.provider.getClass().getName();
      this.runTransformers = "org.spongepowered.asm.launch.MixinLaunchPluginLegacy".equals(providerClass)
         || "org.spongepowered.asm.launch.MixinLaunchPlugin".equals(providerClass)
         || "net.neoforged.fml.loading.mixin.FMLClassBytecodeProvider".equals(providerClass);
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      try {
         if (!mixinClassName.startsWith("ru.vidtu.ksyxis.mixin.")) {
            return true;
         }

         if (this.skipCode) {
            this.provider.getClassNode(targetClassName, this.runTransformers, 7);
         } else {
            this.provider.getClassNode(targetClassName, this.runTransformers);
         }

         return true;
      } catch (ClassNotFoundException cnfe) {
         return false;
      } catch (Throwable t) {
         throw new RuntimeException(
            "Ksyxis: Unexpected plugin error. (targetClassName: " + targetClassName + ", mixinClassName: " + mixinClassName + ", plugin: " + this + ')', t
         );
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

   @Override
   public String toString() {
      return "Ksyxis/KPlugin{provider=" + this.provider + ", skipCode=" + this.skipCode + ", runTransformers=" + this.runTransformers + '}';
   }
}
