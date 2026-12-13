package net.fabricmc.fabric.mixin.resource.conditions;

import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RegistryOps.class)
public interface RegistryOpsAccessor {
   @Accessor("lookupProvider")
   RegistryInfoLookup getRegistryInfoGetter();
}
