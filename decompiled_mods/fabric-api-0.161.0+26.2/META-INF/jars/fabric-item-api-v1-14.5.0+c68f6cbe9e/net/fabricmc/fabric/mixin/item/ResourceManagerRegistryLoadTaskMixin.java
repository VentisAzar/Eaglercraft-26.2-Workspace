package net.fabricmc.fabric.mixin.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.impl.item.EnchantmentUtil;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.resources.RegistryLoadTask.PendingRegistration;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResourceManagerRegistryLoadTask.class)
public class ResourceManagerRegistryLoadTaskMixin {
   @Unique
   private volatile RegistryInfoLookup registryInfoLookup;

   @WrapOperation(method = "lambda$load$2", at = @At(value = "NEW", target = "net/minecraft/resources/RegistryLoadTask$PendingRegistration"))
   private <T> PendingRegistration<?> modify(
      ResourceKey<T> key,
      Either<T, Exception> value,
      RegistrationInfo registrationInfo,
      Operation<PendingRegistration<T>> original,
      @Local(argsOnly = true) Resource resource
   ) {
      if (value.left().isPresent() && value.left().get() instanceof Enchantment enchantment) {
         Enchantment modified = EnchantmentUtil.modify(key, enchantment, EnchantmentUtil.determineSource(resource), this.registryInfoLookup);
         if (modified != null) {
            registrationInfo = new RegistrationInfo(Optional.empty(), registrationInfo.lifecycle());
            value = Either.left(modified);
         }
      }

      return (PendingRegistration<?>)original.call(new Object[]{key, value, registrationInfo});
   }

   @Inject(method = "load", at = @At("HEAD"))
   private void captureRegistries(RegistryInfoLookup context, Executor executor, CallbackInfoReturnable<CompletableFuture<?>> cir) {
      this.registryInfoLookup = context;
   }
}
