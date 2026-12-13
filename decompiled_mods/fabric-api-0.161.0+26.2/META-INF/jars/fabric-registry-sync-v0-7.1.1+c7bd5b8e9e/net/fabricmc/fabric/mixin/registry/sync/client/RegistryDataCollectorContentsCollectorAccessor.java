package net.fabricmc.fabric.mixin.registry.sync.client;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySynchronization.PackedRegistryEntry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.multiplayer.RegistryDataCollector$ContentsCollector")
public interface RegistryDataCollectorContentsCollectorAccessor {
   @Accessor
   Map<ResourceKey<? extends Registry<?>>, List<PackedRegistryEntry>> getElements();
}
