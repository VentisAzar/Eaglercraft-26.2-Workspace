package dev.worldgen.lithostitched.impl.worldgen.surface.rule;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules.SurfaceRule;

public record TransientMergedRule(List<RuleSource> rules, RuleSource original) implements RuleSource {
   public static final MapCodec<RuleSource> CODEC = RuleSource.CODEC
      .xmap(source -> source, source -> source instanceof TransientMergedRule transientMerged ? transientMerged.original : source)
      .fieldOf("original_source");

   public MapCodec<? extends RuleSource> codec() {
      return CODEC;
   }

   public SurfaceRule apply(Context context) {
      if (this.rules.size() == 1) {
         return (SurfaceRule)this.rules.getFirst().apply(context);
      }

      Builder<SurfaceRule> builder = ImmutableList.builder();

      for (RuleSource ruleSource : this.rules) {
         builder.add((SurfaceRule)ruleSource.apply(context));
      }

      builder.add((SurfaceRule)this.original.apply(context));
      return (x, y, z) -> {
         Iterator i$ = builder.build().iterator();

         while (i$.hasNext()) {
            SurfaceRule surfaceRule = (SurfaceRule)i$.next();
            BlockState blockstate = surfaceRule.tryApply(x, y, z);
            if (blockstate != null) {
               return blockstate;
            }
         }

         return null;
      };
   }
}
