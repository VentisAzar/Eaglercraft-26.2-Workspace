package net.fabricmc.fabric.mixin.resource.conditions;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.impl.resource.conditions.ResourceConditionsImpl;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry.PendingTags;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableServerResources.class)
public class ReloadableServerResourcesMixin {
   @Inject(method = "loadResources", at = @At("HEAD"))
   private static void hookReload(
      ResourceManager resourceManager,
      LayeredRegistryAccess<RegistryLayer> dynamicRegistries,
      List<PendingTags<?>> pendingTagLoads,
      FeatureFlagSet enabledFeatures,
      CommandSelection environment,
      PermissionSet permissionPredicate,
      Executor prepareExecutor,
      Executor applyExecutor,
      CallbackInfoReturnable<CompletableFuture<ReloadableServerResources>> cir
   ) {
      ResourceConditionsImpl.currentFeatures = enabledFeatures;
   }
}
