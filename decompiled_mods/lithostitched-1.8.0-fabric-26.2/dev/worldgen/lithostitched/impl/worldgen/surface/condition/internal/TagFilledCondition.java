package dev.worldgen.lithostitched.impl.worldgen.surface.condition.internal;

import com.mojang.serialization.MapCodec;
import dev.worldgen.lithostitched.api.registry.LithostitchedRegistries;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.world.level.levelgen.SurfaceRules.Condition;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;

public record TagFilledCondition(HolderSet<RuleSource> rules) implements ConditionSource {
   public static final MapCodec<TagFilledCondition> CODEC = RegistryCodecs.homogeneousList(LithostitchedRegistries.SURFACE_RULE)
      .fieldOf("tag")
      .xmap(TagFilledCondition::new, TagFilledCondition::rules);

   public MapCodec<? extends ConditionSource> codec() {
      return CODEC;
   }

   public Condition apply(Context context) {
      return () -> this.rules.size() > 0;
   }
}
