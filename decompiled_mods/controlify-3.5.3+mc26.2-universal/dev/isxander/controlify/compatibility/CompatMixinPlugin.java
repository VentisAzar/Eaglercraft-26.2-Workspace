package dev.isxander.controlify.compatibility;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;

public abstract class CompatMixinPlugin implements IMixinConfigPlugin {
   private static final CompatMixinPlugin.Platform PLATFORM = loadPlatform();
   private final boolean compatEnabled;

   protected CompatMixinPlugin() {
      String modId = switch (PLATFORM.loader()) {
         case FABRIC -> this.getFabricModId();
         case NEOFORGE -> this.getNeoforgeModId();
      };
      this.compatEnabled = PLATFORM.impl().isModLoaded(modId);
   }

   private static CompatMixinPlugin.Platform loadPlatform() {
      IMixinService mixinService = MixinService.getService();

      return switch (mixinService.getName()) {
         case "Knot/Fabric" -> new CompatMixinPlugin.Platform(
            CompatMixinPlugin.Loader.FABRIC, loadPlatformImpl(mixinService, "dev.isxander.controlify.fabric.compatibility.FabricCompatMixinPlatform")
         );
         case "FML" -> new CompatMixinPlugin.Platform(
            CompatMixinPlugin.Loader.NEOFORGE, loadPlatformImpl(mixinService, "dev.isxander.controlify.neoforge.compatibility.NeoforgeCompatMixinPlatform")
         );
         default -> throw new IllegalStateException("Unsupported Mixin service: " + mixinService.getName());
      };
   }

   private static CompatMixinPlatform loadPlatformImpl(IMixinService mixinService, String className) {
      try {
         return mixinService.getClassProvider().findClass(className).asSubclass(CompatMixinPlatform.class).getConstructor().newInstance();
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("Failed to load Mixin compatibility platform: " + className, e);
      }
   }

   protected abstract String getModId();

   protected String getFabricModId() {
      return this.getModId();
   }

   protected String getNeoforgeModId() {
      return this.getModId();
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return this.compatEnabled;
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

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   private enum Loader {
      FABRIC,
      NEOFORGE;
   }

   private record Platform(CompatMixinPlugin.Loader loader, CompatMixinPlatform impl) {
   }
}
