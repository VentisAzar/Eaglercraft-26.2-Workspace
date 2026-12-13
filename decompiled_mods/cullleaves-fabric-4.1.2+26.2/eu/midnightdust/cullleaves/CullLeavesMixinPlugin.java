package eu.midnightdust.cullleaves;

import eu.midnightdust.lib.util.PlatformFunctions;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CullLeavesMixinPlugin implements IMixinConfigPlugin {
   private String mixinPackage;

   public void onLoad(String mixinPackage) {
      this.mixinPackage = mixinPackage + ".";
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      String mixinName = mixinClassName.substring(this.mixinPackage.length());
      return mixinName.indexOf(46) < 0 ? true : PlatformFunctions.isModLoaded(mixinName.substring(0, mixinName.indexOf(46)));
   }

   public List<String> getMixins() {
      return null;
   }

   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
