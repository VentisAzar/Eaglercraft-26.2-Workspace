package dev.worldgen.lithostitched.impl.worldgen.surface.rule;

import com.mojang.serialization.MapCodec;
import dev.worldgen.lithostitched.api.registry.LithostitchedRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules.SurfaceRule;

public record ReferenceRule(HolderSet<RuleSource> rules) implements RuleSource {
   public static final MapCodec<ReferenceRule> CODEC = RegistryCodecs.homogeneousList(LithostitchedRegistries.SURFACE_RULE)
      .fieldOf("rules")
      .xmap(ReferenceRule::new, ReferenceRule::rules);

   public MapCodec<? extends RuleSource> codec() {
      return CODEC;
   }

   public SurfaceRule apply(Context context) {
      if (this.rules.size() == 0) {
         return (x, y, z) -> null;
      }

      if (this.rules.size() == 1) {
         return (SurfaceRule)((RuleSource)this.rules.get(0).value()).apply(context);
      }

      SurfaceRule[] sources = this.rules.stream().<RuleSource>map(Holder::value).map(source -> (SurfaceRule)source.apply(context)).toArray(SurfaceRule[]::new);
      return (x, y, z) -> {
         for (SurfaceRule surfaceRule : sources) {
            BlockState blockState = surfaceRule.tryApply(x, y, z);
            if (blockState != null) {
               return blockState;
            }
         }

         return null;
      };
   }
}
