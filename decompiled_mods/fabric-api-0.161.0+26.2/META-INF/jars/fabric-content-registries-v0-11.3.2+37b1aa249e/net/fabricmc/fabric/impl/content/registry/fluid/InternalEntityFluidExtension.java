package net.fabricmc.fabric.impl.content.registry.fluid;

import java.util.Set;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public interface InternalEntityFluidExtension {
   Set<TagKey<Fluid>> fabric_api$getTouchedCustomFluids();
}
