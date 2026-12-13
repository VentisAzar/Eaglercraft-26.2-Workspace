package net.fabricmc.fabric.mixin.datagen.loot;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.loot.EntityLootSubProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLootSubProvider.class)
public interface EntityLootSubProviderAccessor {
   @Accessor
   Provider getRegistries();
}
