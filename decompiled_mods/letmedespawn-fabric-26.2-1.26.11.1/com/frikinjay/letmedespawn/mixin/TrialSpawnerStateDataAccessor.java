package com.frikinjay.letmedespawn.mixin;

import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TrialSpawnerStateData.class)
public interface TrialSpawnerStateDataAccessor {
   @Accessor("currentMobs")
   Set<UUID> letmedespawn$getCurrentMobs();
}
