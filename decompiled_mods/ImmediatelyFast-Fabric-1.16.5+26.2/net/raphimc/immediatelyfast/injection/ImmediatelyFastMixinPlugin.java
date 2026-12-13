package net.raphimc.immediatelyfast.injection;

import java.util.List;
import java.util.Set;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.service.PlatformService;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class ImmediatelyFastMixinPlugin implements IMixinConfigPlugin {
   private String mixinPackage;

   public void onLoad(String mixinPackage) {
      this.mixinPackage = mixinPackage + ".";
      ImmediatelyFast.earlyInit();
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!mixinClassName.startsWith(this.mixinPackage)) {
         return false;
      } else {
         String mixinName = mixinClassName.substring(this.mixinPackage.length());
         String packageName = mixinName.substring(0, mixinName.lastIndexOf(46));
         if (!ImmediatelyFast.config.enhanced_batching && packageName.startsWith("enhanced_batching")) {
            return false;
         } else if (!ImmediatelyFast.config.font_atlas_resizing && packageName.startsWith("font_atlas_resizing")) {
            return false;
         } else if (!ImmediatelyFast.config.map_atlas_generation && packageName.startsWith("map_atlas_generation")) {
            return false;
         } else if (!ImmediatelyFast.config.skip_text_translucency_sorting && packageName.startsWith("skip_text_translucency_sorting")) {
            return false;
         } else if (!ImmediatelyFast.config.fast_text_lookup && packageName.startsWith("fast_text_lookup")) {
            return false;
         } else if (!ImmediatelyFast.config.avoid_redundant_framebuffer_switching && packageName.startsWith("avoid_redundant_framebuffer_switching")) {
            return false;
         } else if (!ImmediatelyFast.config.fix_slow_buffer_upload_on_apple_gpu && packageName.startsWith("fix_slow_buffer_upload_on_apple_gpu")) {
            return false;
         } else if (!ImmediatelyFast.config.batch_animated_item_updates && packageName.startsWith("batch_animated_item_updates")) {
            return false;
         } else if (ImmediatelyFast.config.experimental_disable_resource_pack_conflict_handling && packageName.startsWith("resource_pack_conflict_handling")) {
            return false;
         } else if (!ImmediatelyFast.config.experimental_sign_text_buffering && packageName.startsWith("sign_text_buffering")) {
            return false;
         } else {
            return !ImmediatelyFast.config.debug_only_print_additional_error_information && packageName.startsWith("print_additional_error_information")
               ? false
               : !packageName.startsWith("enhanced_batching.compat.iris") || !PlatformService.INSTANCE.getModVersion("iris").isEmpty();
         }
      }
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
