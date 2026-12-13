package dev.worldgen.lithostitched.impl.worldgen.surface.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;

public record AllOfCondition(List<ConditionSource> conditions) implements ConditionSource {
   public static final MapCodec<AllOfCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ConditionSource.CODEC.listOf().fieldOf("conditions").forGetter(AllOfCondition::conditions))
         .apply(instance, AllOfCondition::new)
   );

   public MapCodec<? extends ConditionSource> codec() {
      return CODEC;
   }

   public net.minecraft.world.level.levelgen.SurfaceRules.Condition apply(Context context) {
      return new AllOfCondition.Condition(
         this.conditions.stream().map(source -> (net.minecraft.world.level.levelgen.SurfaceRules.Condition)source.apply(context)).toList()
      );
   }

   private record Condition(List<net.minecraft.world.level.levelgen.SurfaceRules.Condition> conditions)
      implements net.minecraft.world.level.levelgen.SurfaceRules.Condition {
      public boolean test() {
         for (net.minecraft.world.level.levelgen.SurfaceRules.Condition condition : this.conditions) {
            if (!condition.test()) {
               return false;
            }
         }

         return true;
      }
   }
}
