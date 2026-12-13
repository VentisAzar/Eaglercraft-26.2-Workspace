package com.mr_toad.lib.api.mixins;

import com.mr_toad.lib.core.ToadLib;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public abstract class SupportOptionalMixinsMixinPlugin implements IMixinConfigPlugin {
   public static final Marker TOAD_MXS = MarkerFactory.getMarker("MixinsByToadLib");

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      ClassNode node;
      try {
         node = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName);
      } catch (ClassNotFoundException | IOException e) {
         ToadLib.LOGGER.warn(TOAD_MXS, "Cannot find class node", e);
         return false;
      }

      if (node != null && node.invisibleAnnotations != null) {
         for (AnnotationNode annotationNode : node.invisibleAnnotations) {
            if (annotationNode.desc.equals("L" + OptionalMixin.class.getName().replace('.', '/') + ";")) {
               List<Object> values = annotationNode.values;
               boolean flag = values.size() < 4 || (Boolean)values.get(3);

               try {
                  String name = values.get(1).toString();
                  MixinService.getService().getBytecodeProvider().getClassNode(name);
                  ToadLib.LOGGER.debug(TOAD_MXS, "Find optional mixin {}", name);
                  if (!flag) {
                     return false;
                  }
               } catch (ClassNotFoundException | IOException e) {
                  ToadLib.LOGGER.warn(TOAD_MXS, "Cannot find class node", e);
                  if (flag) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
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
