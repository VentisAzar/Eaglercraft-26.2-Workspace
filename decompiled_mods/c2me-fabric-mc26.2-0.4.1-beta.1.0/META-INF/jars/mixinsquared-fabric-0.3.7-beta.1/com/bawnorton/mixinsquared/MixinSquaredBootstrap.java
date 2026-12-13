package com.bawnorton.mixinsquared;

import com.bawnorton.mixinsquared.adjuster.ExtensionAnnotationAdjust;
import com.bawnorton.mixinsquared.canceller.ExtensionCancelApplication;
import com.bawnorton.mixinsquared.ext.ExtensionRegistrar;
import com.bawnorton.mixinsquared.ext.MixinSquaredExtension;
import com.bawnorton.mixinsquared.reflection.ExtensionsExtension;
import com.bawnorton.mixinsquared.selector.DynamicSelectorHandler;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import java.util.stream.Collectors;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.injection.selectors.TargetSelector;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;

public final class MixinSquaredBootstrap {
   public static final String NAME = "mixinsquared";
   public static final String VERSION = "0.3.7-beta.1";
   private static boolean initialized = false;

   public static void init() {
      if (!initialized) {
         initialized = true;
         TargetSelector.register(DynamicSelectorHandler.class, "MixinSquared");
         ExtensionRegistrar.register(new ExtensionCancelApplication());
         ExtensionRegistrar.register(new ExtensionAnnotationAdjust());
      }
   }

   public static void reOrderExtensions() {
      IMixinTransformer transformer = (IMixinTransformer)MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
      ExtensionsExtension.tryAs(transformer.getExtensions(), extensionsExtension -> {
         List<IExtension> extensions = extensionsExtension.getExtensions();
         List<IExtension> mixinSquaredExtensions = extensions.stream().filter(MixinSquaredExtension.class::isInstance).collect(Collectors.toList());
         extensions.removeAll(mixinSquaredExtensions);
         extensions.addAll(0, mixinSquaredExtensions);
         List<IExtension> activeExtensions = extensionsExtension.getActiveExtensions();
         Builder<IExtension> builder = ImmutableList.builder();
         activeExtensions.stream().filter(MixinSquaredExtension.class::isInstance).forEach(builder::add);
         activeExtensions.stream().filter(extension -> !(extension instanceof MixinSquaredExtension)).forEach(builder::add);
         extensionsExtension.setActiveExtensions(builder.build());
      });
   }
}
