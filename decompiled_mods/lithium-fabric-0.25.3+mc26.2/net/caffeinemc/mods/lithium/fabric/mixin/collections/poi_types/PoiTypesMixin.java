package net.caffeinemc.mods.lithium.fabric.mixin.collections.poi_types;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.Map;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PoiTypes.class)
public class PoiTypesMixin {
   @Mutable
   @Shadow
   @Final
   private static Map<BlockState, PoiType> TYPE_BY_STATE = new Reference2ReferenceOpenHashMap(PoiTypesMixin.TYPE_BY_STATE);
}
