package com.bawnorton.mixinsquared;

import com.bawnorton.mixinsquared.selector.DynamicSelectorHandler;
import com.bawnorton.mixinsquared.util.SimpleMessager;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.spongepowered.asm.mixin.injection.selectors.TargetSelector;
import org.spongepowered.asm.util.logging.MessageRouter;

@SupportedAnnotationTypes({})
@Internal
public final class MixinSquaredAnnotationProcessor extends AbstractProcessor {
   private static boolean setupLogging() {
      try {
         MessageRouter.setMessager(new SimpleMessager());
         return true;
      } catch (NoClassDefFoundError e) {
         return false;
      }
   }

   @Override
   public SourceVersion getSupportedSourceVersion() {
      return SourceVersion.latestSupported();
   }

   @Override
   public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
      return true;
   }

   static {
      if (setupLogging()) {
         TargetSelector.register(DynamicSelectorHandler.class, "MixinSquared");
      }
   }
}
