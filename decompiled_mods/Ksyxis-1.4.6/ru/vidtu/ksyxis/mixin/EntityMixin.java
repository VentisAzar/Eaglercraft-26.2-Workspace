package ru.vidtu.ksyxis.mixin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {"net.minecraft.entity.Entity", "net.minecraft.class_864", "net.minecraft.unmapped.C_0539808"}, remap = false)
@Pseudo
public final class EntityMixin {
   private EntityMixin() {
   }

   @Inject(method = "<clinit>", at = @At("RETURN"), remap = false)
   private static void ksyxis_clinit_return(CallbackInfo ci) {
      Logger logger = null;
      Lookup lookup = MethodHandles.lookup();
      Class<?> currentClass = lookup.lookupClass();

      for (String field : new String[]{"nextEntityID", "entityCount", "nextNetworkId", "field_70152_a", "field_3219", "f_7990365"}) {
         try {
            MethodHandle setter = lookup.findStaticSetter(currentClass, field, int.class);
            setter.invokeExact((int)1);
            return;
         } catch (Throwable var9) {
         }
      }
   }
}
