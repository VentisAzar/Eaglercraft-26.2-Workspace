package com.bawnorton.mixinsquared.adjuster;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.RemappableAnnotationNode;
import com.bawnorton.mixinsquared.ext.MixinSquaredExtension;
import com.bawnorton.mixinsquared.reflection.MixinInfoExtension;
import com.bawnorton.mixinsquared.reflection.StateExtension;
import com.bawnorton.mixinsquared.reflection.TargetClassContextExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.stream.Collectors;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;
import org.spongepowered.asm.service.MixinService;

@Internal
public final class ExtensionAnnotationAdjust implements IExtension, MixinSquaredExtension {
   private static final ILogger LOGGER = MixinService.getService().getLogger("mixinsquared-annotation-adjuster");

   public boolean checkActive(MixinEnvironment environment) {
      return true;
   }

   public void preApply(ITargetClassContext context) {
      TargetClassContextExtension.tryAs(
         context,
         contextExtension -> {
            SortedSet<IMixinInfo> mixinInfos = contextExtension.getMixins();
            mixinInfos.forEach(
               mixinInfo -> MixinInfoExtension.tryAs(
                  mixinInfo,
                  mixinInfoExtension -> {
                     ClassNode mixinClassNode = mixinInfo.getClassNode(0);
                     List<String> targetClassNames = mixinInfo.getTargetClasses().stream().map(s -> s.replaceAll("/", ".")).collect(Collectors.toList());
                     String mixinClassName = mixinInfo.getClassName();
                     List<MethodNode> methodNodes = mixinClassNode.methods;
                     methodNodes.forEach(
                        methodNode -> {
                           List<AnnotationNode> visibleAnnotations = methodNode.visibleAnnotations;
                           if (visibleAnnotations != null) {
                              List<AdjustableAnnotationNode> postAdjust = new ArrayList<>();

                              for (AnnotationNode annotationNode : visibleAnnotations) {
                                 AdjustableAnnotationNode preAdjusted = AdjustableAnnotationNode.fromNode(annotationNode);
                                 AdjustableAnnotationNode initial = preAdjusted.copy();
                                 if (preAdjusted instanceof RemappableAnnotationNode) {
                                    RemappableAnnotationNode remappable = (RemappableAnnotationNode)preAdjusted;
                                    remappable.setRemapper(node -> node.applyRefmap(mixinInfoExtension::remapClassName));
                                 }

                                 AdjustableAnnotationNode postAdjusted = MixinAnnotationAdjusterRegistrar.adjust(
                                    targetClassNames,
                                    mixinClassName,
                                    methodNode,
                                    preAdjusted,
                                    (adjuster, node) -> {
                                       LOGGER.warn("Modified mixin \"{}\". Check debug logs for more information.", new Object[]{mixinClassName});
                                       LOGGER.debug(
                                          "Adjuster \"{}\" modified annotation on method \"{}\" in mixin \"{}\"",
                                          new Object[]{adjuster, methodNode.name + methodNode.desc, mixinClassName}
                                       );
                                       LOGGER.debug("Pre-adjustment: {}", new Object[]{initial});
                                       LOGGER.debug("Post-adjustment: {}", new Object[]{node == null ? "null" : node});
                                    }
                                 );
                                 if (postAdjusted != null) {
                                    postAdjust.add(postAdjusted);
                                 }
                              }

                              visibleAnnotations.clear();
                              visibleAnnotations.addAll(postAdjust);
                           }
                        }
                     );
                     StateExtension.tryAs(mixinInfoExtension.getState(), stateExtension -> stateExtension.setClassNode(mixinClassNode));
                  }
               )
            );
         }
      );
   }

   public void postApply(ITargetClassContext context) {
   }

   public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
   }
}
