package com.terraformersmc.cinderscapes.placementmodifier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.terraformersmc.cinderscapes.init.CinderscapesPlacementModifierTypes;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SafelistRangeCeilingPlacementModifier extends PlacementModifier {
   public static final MapCodec<SafelistRangeCeilingPlacementModifier> MODIFIER_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(provider -> provider.minOffset),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(provider -> provider.maxOffset),
            BlockState.CODEC.listOf().fieldOf("safelist").forGetter(provider -> provider.safelist)
         )
         .apply(instance, SafelistRangeCeilingPlacementModifier::new)
   );
   private final List<BlockState> safelist;
   private final VerticalAnchor minOffset;
   private final VerticalAnchor maxOffset;

   public SafelistRangeCeilingPlacementModifier(VerticalAnchor minOffset, VerticalAnchor maxOffset, List<BlockState> safelist) {
      this.safelist = safelist;
      this.minOffset = minOffset;
      this.maxOffset = maxOffset;
   }

   public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
      int x = pos.getX();
      int z = pos.getZ();
      MutableBlockPos testPos = new MutableBlockPos(x, 0, z);
      MutableBlockPos offsetPos = new MutableBlockPos(x, 0, z);
      List<Integer> ys = IntStream.range(this.minOffset.resolveY(context), this.maxOffset.resolveY(context)).filter(y -> {
         testPos.setY(y);
         offsetPos.setY(y + 1);
         BlockState testState = context.getBlockState(testPos);
         BlockState offsetState = context.getBlockState(offsetPos);
         return testState.isAir() && offsetState.canOcclude() && this.safelist.contains(offsetState);
      }).boxed().toList();
      if (ys.size() > 0) {
         testPos.setY(ys.get(random.nextInt(ys.size())));
      } else {
         testPos.setY(0);
      }

      return Stream.of(testPos);
   }

   public PlacementModifierType<?> type() {
      return CinderscapesPlacementModifierTypes.COUNT_CEILING;
   }
}
