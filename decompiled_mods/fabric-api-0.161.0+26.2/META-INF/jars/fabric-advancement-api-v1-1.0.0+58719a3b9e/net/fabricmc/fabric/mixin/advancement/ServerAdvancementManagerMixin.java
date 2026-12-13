package net.fabricmc.fabric.mixin.advancement;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.advancement.v1.AdvancementEvents;
import net.fabricmc.fabric.api.advancement.v1.AdvancementSource;
import net.fabricmc.fabric.api.advancement.v1.FabricAdvancementBuilder;
import net.fabricmc.fabric.impl.advancement.AdvancementSourceTracker;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerAdvancementManager.class)
abstract class ServerAdvancementManagerMixin {
   @Shadow
   @Final
   private Provider registries;

   @Inject(
      method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
      at = @At("HEAD")
   )
   private void onApply(Map<Identifier, Advancement> preparations, ResourceManager manager, ProfilerFiller profiler, CallbackInfo ci) {
      Map<Identifier, AdvancementSource> sources = AdvancementSourceTracker.remove(preparations);
      Map<Identifier, Advancement> modifiedAdvancements = new HashMap<>();
      preparations.forEach(
         (id, advancement) -> {
            AdvancementSource source = sources.getOrDefault(id, AdvancementSource.DATA_PACK);
            Advancement replacement = ((AdvancementEvents.Replace)AdvancementEvents.REPLACE.invoker())
               .replaceAdvancement(id, advancement, source, this.registries);
            if (replacement != null) {
               advancement = replacement;
               source = AdvancementSource.REPLACED;
            }

            Builder builder = FabricAdvancementBuilder.copyOf(advancement);
            ((AdvancementEvents.Modify)AdvancementEvents.MODIFY.invoker()).modifyAdvancement(id, builder, source, this.registries);
            modifiedAdvancements.put(id, builder.build(id).value());
         }
      );
      preparations.clear();
      preparations.putAll(modifiedAdvancements);
   }

   @Inject(
      method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
      at = @At("RETURN")
   )
   private void onLoaded(Map<Identifier, Advancement> preparations, ResourceManager manager, ProfilerFiller profiler, CallbackInfo ci) {
      ((AdvancementEvents.Loaded)AdvancementEvents.ALL_LOADED.invoker()).onAdvancementsLoaded(manager, preparations, this.registries);
   }
}
