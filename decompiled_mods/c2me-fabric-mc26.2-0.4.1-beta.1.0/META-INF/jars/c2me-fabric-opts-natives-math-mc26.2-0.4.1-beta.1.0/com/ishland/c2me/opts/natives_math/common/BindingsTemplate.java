package com.ishland.c2me.opts.natives_math.common;

import com.ishland.c2me.base.common.util.MemoryUtil;
import com.ishland.c2me.base.mixin.access.IInterpolatedNoiseSampler;
import com.ishland.c2me.base.mixin.access.IMultiNoiseUtilSearchTree;
import com.ishland.c2me.base.mixin.access.IMultiNoiseUtilSearchTreeTreeBranchNode;
import com.ishland.c2me.base.mixin.access.IMultiNoiseUtilSearchTreeTreeLeafNode;
import com.ishland.c2me.base.mixin.access.IMultiNoiseUtilSearchTreeTreeNode;
import com.ishland.c2me.base.mixin.access.IOctavePerlinNoiseSampler;
import com.ishland.c2me.base.mixin.access.IPerlinNoiseSampler;
import com.ishland.flowsched.util.Assertions;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.foreign.MemoryLayout.PathElement;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.Parameter;
import net.minecraft.world.level.biome.Climate.RTree;
import net.minecraft.world.level.biome.Climate.RTree.Leaf;
import net.minecraft.world.level.biome.Climate.RTree.Node;
import net.minecraft.world.level.biome.Climate.RTree.SubTree;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public class BindingsTemplate {
   public static final MethodHandle c2me_natives_noise_perlin_sample = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE,
            ValueLayout.JAVA_DOUBLE
         ),
         Option.critical(true)
      );
   public static final MethodHandle c2me_natives_noise_perlin_double = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE),
         Option.critical(false)
      );
   public static final MethodHandle c2me_natives_noise_perlin_double_ptr = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_LONG, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE),
         Option.critical(false)
      );
   public static final MethodHandle c2me_natives_noise_perlin_double_batch = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.ofVoid(
            ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT
         ),
         Option.critical(true)
      );
   public static final MethodHandle c2me_natives_noise_perlin_double_batch_ptr = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.ofVoid(
            ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT
         ),
         Option.critical(true)
      );
   public static final StructLayout double_octave_sampler_data = MemoryLayout.structLayout(
         ValueLayout.JAVA_LONG.withName("length"),
         ValueLayout.JAVA_DOUBLE.withName("amplitude"),
         ValueLayout.JAVA_INT.withName("need_shift"),
         ValueLayout.JAVA_INT.withName("lacunarity_powd"),
         ValueLayout.JAVA_INT.withName("persistence_powd"),
         ValueLayout.JAVA_INT.withName("sampler_permutations"),
         ValueLayout.JAVA_INT.withName("sampler_originX"),
         ValueLayout.JAVA_INT.withName("sampler_originY"),
         ValueLayout.JAVA_INT.withName("sampler_originZ"),
         ValueLayout.JAVA_INT.withName("amplitudes")
      )
      .withByteAlignment(64L)
      .withName("double_double_octave_sampler_data");
   public static final VarHandle double_octave_sampler_data$length = double_octave_sampler_data.varHandle(PathElement.groupElement("length"));
   public static final VarHandle double_octave_sampler_data$amplitude = double_octave_sampler_data.varHandle(PathElement.groupElement("amplitude"));
   public static final VarHandle double_octave_sampler_data$need_shift = double_octave_sampler_data.varHandle(PathElement.groupElement("need_shift"));
   public static final VarHandle double_octave_sampler_data$lacunarity_powd = double_octave_sampler_data.varHandle(PathElement.groupElement("lacunarity_powd"));
   public static final VarHandle double_octave_sampler_data$persistence_powd = double_octave_sampler_data.varHandle(
      PathElement.groupElement("persistence_powd")
   );
   public static final VarHandle double_octave_sampler_data$sampler_permutations = double_octave_sampler_data.varHandle(
      PathElement.groupElement("sampler_permutations")
   );
   public static final VarHandle double_octave_sampler_data$sampler_originX = double_octave_sampler_data.varHandle(PathElement.groupElement("sampler_originX"));
   public static final VarHandle double_octave_sampler_data$sampler_originY = double_octave_sampler_data.varHandle(PathElement.groupElement("sampler_originY"));
   public static final VarHandle double_octave_sampler_data$sampler_originZ = double_octave_sampler_data.varHandle(PathElement.groupElement("sampler_originZ"));
   public static final VarHandle double_octave_sampler_data$amplitudes = double_octave_sampler_data.varHandle(PathElement.groupElement("amplitudes"));
   public static final MethodHandle c2me_natives_noise_interpolated = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE),
         Option.critical(false)
      );
   public static final MethodHandle c2me_natives_noise_interpolated_ptr = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_LONG, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE),
         Option.critical(false)
      );
   public static final StructLayout interpolated_noise_sub_sampler = MemoryLayout.structLayout(
         ValueLayout.JAVA_INT.withName("length"),
         ValueLayout.JAVA_INT.withName("sampler_permutations"),
         ValueLayout.JAVA_INT.withName("sampler_originX"),
         ValueLayout.JAVA_INT.withName("sampler_originY"),
         ValueLayout.JAVA_INT.withName("sampler_originZ"),
         ValueLayout.JAVA_INT.withName("sampler_mulFactor")
      )
      .withName("interpolated_noise_sub_sampler_t");
   public static final StructLayout interpolated_noise_sampler = MemoryLayout.structLayout(
         ValueLayout.JAVA_DOUBLE.withName("scaledXzScale"),
         ValueLayout.JAVA_DOUBLE.withName("scaledYScale"),
         ValueLayout.JAVA_DOUBLE.withName("xzFactor"),
         ValueLayout.JAVA_DOUBLE.withName("yFactor"),
         ValueLayout.JAVA_DOUBLE.withName("smearScaleMultiplier"),
         ValueLayout.JAVA_DOUBLE.withName("xzScale"),
         ValueLayout.JAVA_DOUBLE.withName("yScale"),
         interpolated_noise_sub_sampler.withName("lower"),
         interpolated_noise_sub_sampler.withName("upper"),
         interpolated_noise_sub_sampler.withName("normal")
      )
      .withByteAlignment(32L)
      .withName("interpolated_noise_sampler_t");
   public static final VarHandle interpolated_noise_sampler$scaledXzScale = interpolated_noise_sampler.varHandle(PathElement.groupElement("scaledXzScale"));
   public static final VarHandle interpolated_noise_sampler$scaledYScale = interpolated_noise_sampler.varHandle(PathElement.groupElement("scaledYScale"));
   public static final VarHandle interpolated_noise_sampler$xzFactor = interpolated_noise_sampler.varHandle(PathElement.groupElement("xzFactor"));
   public static final VarHandle interpolated_noise_sampler$yFactor = interpolated_noise_sampler.varHandle(PathElement.groupElement("yFactor"));
   public static final VarHandle interpolated_noise_sampler$smearScaleMultiplier = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("smearScaleMultiplier")
   );
   public static final VarHandle interpolated_noise_sampler$xzScale = interpolated_noise_sampler.varHandle(PathElement.groupElement("xzScale"));
   public static final VarHandle interpolated_noise_sampler$yScale = interpolated_noise_sampler.varHandle(PathElement.groupElement("yScale"));
   public static final VarHandle interpolated_noise_sampler$lower$sampler_permutations = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("sampler_permutations")
   );
   public static final VarHandle interpolated_noise_sampler$lower$sampler_originX = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("sampler_originX")
   );
   public static final VarHandle interpolated_noise_sampler$lower$sampler_originY = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("sampler_originY")
   );
   public static final VarHandle interpolated_noise_sampler$lower$sampler_originZ = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("sampler_originZ")
   );
   public static final VarHandle interpolated_noise_sampler$lower$sampler_mulFactor = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("sampler_mulFactor")
   );
   public static final VarHandle interpolated_noise_sampler$lower$length = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("lower"), PathElement.groupElement("length")
   );
   public static final VarHandle interpolated_noise_sampler$upper$sampler_permutations = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("sampler_permutations")
   );
   public static final VarHandle interpolated_noise_sampler$upper$sampler_originX = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("sampler_originX")
   );
   public static final VarHandle interpolated_noise_sampler$upper$sampler_originY = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("sampler_originY")
   );
   public static final VarHandle interpolated_noise_sampler$upper$sampler_originZ = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("sampler_originZ")
   );
   public static final VarHandle interpolated_noise_sampler$upper$sampler_mulFactor = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("sampler_mulFactor")
   );
   public static final VarHandle interpolated_noise_sampler$upper$length = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("upper"), PathElement.groupElement("length")
   );
   public static final VarHandle interpolated_noise_sampler$normal$sampler_permutations = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("sampler_permutations")
   );
   public static final VarHandle interpolated_noise_sampler$normal$sampler_originX = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("sampler_originX")
   );
   public static final VarHandle interpolated_noise_sampler$normal$sampler_originY = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("sampler_originY")
   );
   public static final VarHandle interpolated_noise_sampler$normal$sampler_originZ = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("sampler_originZ")
   );
   public static final VarHandle interpolated_noise_sampler$normal$sampler_mulFactor = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("sampler_mulFactor")
   );
   public static final VarHandle interpolated_noise_sampler$normal$length = interpolated_noise_sampler.varHandle(
      PathElement.groupElement("normal"), PathElement.groupElement("length")
   );
   public static final MethodHandle c2me_natives_end_islands_sample = NativeLoader.linker
      .downcallHandle(FunctionDescriptor.of(ValueLayout.JAVA_FLOAT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), Option.critical(true));
   public static final MethodHandle c2me_natives_end_islands_sample_ptr = NativeLoader.linker
      .downcallHandle(FunctionDescriptor.of(ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), Option.critical(false));
   public static final MethodHandle c2me_natives_biome_access_sample = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT),
         Option.critical(false)
      );
   public static final MethodHandle c2me_natives_aquifer_refreshDistPosIdx = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.ofVoid(
            ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
         ),
         Option.critical(true)
      );
   public static final MethodHandle c2me_natives_aquifer_refreshDistPosIdx_ptr = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.ofVoid(
            ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
         ),
         Option.critical(true)
      );
   public static final MethodHandle c2me_natives_biome_search_tree_calc_args = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT
         ),
         Option.critical(true)
      );
   public static final MethodHandle c2me_natives_biome_search_tree_calc_args_ptr = NativeLoader.linker
      .downcallHandle(
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT,
            ValueLayout.JAVA_SHORT
         ),
         Option.critical(true)
      );
   public static final StructLayout biome_search_tree_node = MemoryLayout.structLayout(
         ValueLayout.JAVA_INT.withName("state"),
         MemoryLayout.unionLayout(
               MemoryLayout.structLayout(MemoryLayout.sequenceLayout(7L, ValueLayout.JAVA_INT).withName("children_offset")).withName("branch_children"),
               MemoryLayout.structLayout(
                     MemoryLayout.sequenceLayout(7L, ValueLayout.JAVA_SHORT).withName("maxs"),
                     MemoryLayout.sequenceLayout(7L, ValueLayout.JAVA_SHORT).withName("mins")
                  )
                  .withName("node_minmaxs")
            )
            .withName("union0")
      )
      .withName("biome_search_tree_node_t");
   public static final VarHandle biome_search_tree_node$state = biome_search_tree_node.varHandle(PathElement.groupElement("state"));

   public static MemorySegment double_octave_sampler_data$create(
      Arena arena, PerlinNoise firstSampler, PerlinNoise secondSampler, double amplitude, boolean int8
   ) {
      long nonNullSamplerCount = 0L;

      for (ImprovedNoise sampler : ((IOctavePerlinNoiseSampler)firstSampler).getOctaveSamplers()) {
         if (sampler != null) {
            nonNullSamplerCount++;
         }
      }

      for (ImprovedNoise sampler : ((IOctavePerlinNoiseSampler)secondSampler).getOctaveSamplers()) {
         if (sampler != null) {
            nonNullSamplerCount++;
         }
      }

      long need_shift_offset = double_octave_sampler_data.byteSize();
      long lacunarity_powd_offset = MemoryUtil.roundUp(need_shift_offset + nonNullSamplerCount, 64L);
      long persistence_powd_offset = MemoryUtil.roundUp(lacunarity_powd_offset + nonNullSamplerCount * 8L, 64L);
      long sampler_permutations_offset = MemoryUtil.roundUp(persistence_powd_offset + nonNullSamplerCount * 8L, 64L);
      long sampler_originX_offset = MemoryUtil.roundUp(sampler_permutations_offset + nonNullSamplerCount * 256L * (int8 ? 1 : 4), 64L);
      long sampler_originY_offset = MemoryUtil.roundUp(sampler_originX_offset + nonNullSamplerCount * 8L, 64L);
      long sampler_originZ_offset = MemoryUtil.roundUp(sampler_originY_offset + nonNullSamplerCount * 8L, 64L);
      long amplitudes_offset = MemoryUtil.roundUp(sampler_originZ_offset + nonNullSamplerCount * 8L, 64L);
      MemorySegment data = arena.allocate(MemoryUtil.roundUp(amplitudes_offset + nonNullSamplerCount * 8L, 64L), 64L);
      MemorySegment need_shift = data.asSlice(need_shift_offset, nonNullSamplerCount, 1L);
      MemorySegment lacunarity_powd = data.asSlice(lacunarity_powd_offset, nonNullSamplerCount * 8L, 64L);
      MemorySegment persistence_powd = data.asSlice(persistence_powd_offset, nonNullSamplerCount * 8L, 64L);
      MemorySegment sampler_permutations = data.asSlice(sampler_permutations_offset, nonNullSamplerCount * 256L * (int8 ? 1 : 4), 64L);
      MemorySegment sampler_originX = data.asSlice(sampler_originX_offset, nonNullSamplerCount * 8L, 64L);
      MemorySegment sampler_originY = data.asSlice(sampler_originY_offset, nonNullSamplerCount * 8L, 64L);
      MemorySegment sampler_originZ = data.asSlice(sampler_originZ_offset, nonNullSamplerCount * 8L, 64L);
      MemorySegment amplitudes = data.asSlice(amplitudes_offset, nonNullSamplerCount * 8L, 64L);
      double_octave_sampler_data$length.set((MemorySegment)data, (long)0L, (long)nonNullSamplerCount);
      double_octave_sampler_data$amplitude.set((MemorySegment)data, (long)0L, (double)amplitude);
      double_octave_sampler_data$need_shift.set((MemorySegment)data, (long)0L, (int)((int)need_shift_offset));
      double_octave_sampler_data$lacunarity_powd.set((MemorySegment)data, (long)0L, (int)((int)lacunarity_powd_offset));
      double_octave_sampler_data$persistence_powd.set((MemorySegment)data, (long)0L, (int)((int)persistence_powd_offset));
      double_octave_sampler_data$sampler_permutations.set((MemorySegment)data, (long)0L, (int)((int)sampler_permutations_offset));
      double_octave_sampler_data$sampler_originX.set((MemorySegment)data, (long)0L, (int)((int)sampler_originX_offset));
      double_octave_sampler_data$sampler_originY.set((MemorySegment)data, (long)0L, (int)((int)sampler_originY_offset));
      double_octave_sampler_data$sampler_originZ.set((MemorySegment)data, (long)0L, (int)((int)sampler_originZ_offset));
      double_octave_sampler_data$amplitudes.set((MemorySegment)data, (long)0L, (int)((int)amplitudes_offset));
      long index = 0L;
      ImprovedNoise[] octaveSamplers = ((IOctavePerlinNoiseSampler)firstSampler).getOctaveSamplers();
      int i = 0;

      for (int octaveSamplersLength = octaveSamplers.length; i < octaveSamplersLength; i++) {
         ImprovedNoise sampler = octaveSamplers[i];
         if (sampler != null) {
            need_shift.set(ValueLayout.JAVA_BOOLEAN, index, false);
            lacunarity_powd.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)firstSampler).getLacunarity() * Math.pow(2.0, i));
            persistence_powd.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)firstSampler).getPersistence() * Math.pow(2.0, -i));
            MemorySegment.copy(
               int8
                  ? MemorySegment.ofArray(((IPerlinNoiseSampler)sampler).getPermutation())
                  : MemorySegment.ofArray(MemoryUtil.byte2int(((IPerlinNoiseSampler)sampler).getPermutation())),
               0L,
               sampler_permutations,
               index * 256L * (int8 ? 1L : 4L),
               256L * (int8 ? 1L : 4L)
            );
            sampler_originX.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.xo);
            sampler_originY.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.yo);
            sampler_originZ.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.zo);
            amplitudes.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)firstSampler).getAmplitudes().getDouble(i));
            index++;
         }
      }

      octaveSamplers = ((IOctavePerlinNoiseSampler)secondSampler).getOctaveSamplers();
      i = 0;

      for (int octaveSamplersLength = octaveSamplers.length; i < octaveSamplersLength; i++) {
         ImprovedNoise sampler = octaveSamplers[i];
         if (sampler != null) {
            need_shift.set(ValueLayout.JAVA_BOOLEAN, index, true);
            lacunarity_powd.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)secondSampler).getLacunarity() * Math.pow(2.0, i));
            persistence_powd.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)secondSampler).getPersistence() * Math.pow(2.0, -i));
            MemorySegment.copy(
               int8
                  ? MemorySegment.ofArray(((IPerlinNoiseSampler)sampler).getPermutation())
                  : MemorySegment.ofArray(MemoryUtil.byte2int(((IPerlinNoiseSampler)sampler).getPermutation())),
               0L,
               sampler_permutations,
               index * 256L * (int8 ? 1L : 4L),
               256L * (int8 ? 1L : 4L)
            );
            sampler_originX.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.xo);
            sampler_originY.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.yo);
            sampler_originZ.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.zo);
            amplitudes.set(ValueLayout.JAVA_DOUBLE, index * 8L, ((IOctavePerlinNoiseSampler)secondSampler).getAmplitudes().getDouble(i));
            index++;
         }
      }

      VarHandle.fullFence();
      return data;
   }

   public static boolean interpolated_noise_sampler$isSpecializedBase3dNoiseFunction(BlendedNoise interpolated) {
      return IntStream.range(0, 16)
               .<ImprovedNoise>mapToObj(((IInterpolatedNoiseSampler)interpolated).getLowerInterpolatedNoise()::getOctaveNoise)
               .filter(Objects::nonNull)
               .count()
            == 16L
         && IntStream.range(0, 16)
               .<ImprovedNoise>mapToObj(((IInterpolatedNoiseSampler)interpolated).getUpperInterpolatedNoise()::getOctaveNoise)
               .filter(Objects::nonNull)
               .count()
            == 16L
         && IntStream.range(0, 8)
               .<ImprovedNoise>mapToObj(((IInterpolatedNoiseSampler)interpolated).getInterpolationNoise()::getOctaveNoise)
               .filter(Objects::nonNull)
               .count()
            == 8L;
   }

   public static MemorySegment interpolated_noise_sampler$create(Arena arena, BlendedNoise interpolated, boolean int8) {
      MemorySegment data = arena.allocate(MemoryUtil.roundUp(interpolated_noise_sampler.byteSize(), 64L) + 40960L + 1280L, 64L);
      interpolated_noise_sampler$scaledXzScale.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getScaledXzScale());
      interpolated_noise_sampler$scaledYScale.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getScaledYScale());
      interpolated_noise_sampler$xzFactor.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getXzFactor());
      interpolated_noise_sampler$yFactor.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getYFactor());
      interpolated_noise_sampler$smearScaleMultiplier.set(
         (MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getSmearScaleMultiplier()
      );
      interpolated_noise_sampler$xzScale.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getXzScale());
      interpolated_noise_sampler$yScale.set((MemorySegment)data, (long)0L, (double)((IInterpolatedNoiseSampler)interpolated).getYScale());
      long sampler_permutations_offset = MemoryUtil.roundUp(interpolated_noise_sampler.byteSize(), 64L);
      long sampler_originX_offset = sampler_permutations_offset + 10240L * (int8 ? 1L : 4L);
      long sampler_originY_offset = sampler_originX_offset + 320L;
      long sampler_originZ_offset = sampler_originY_offset + 320L;
      long sampler_mulFactor_offset = sampler_originZ_offset + 320L;
      MemorySegment sampler_permutations = data.asSlice(sampler_permutations_offset, 10240L * (int8 ? 1L : 4L), 64L);
      MemorySegment sampler_originX = data.asSlice(sampler_originX_offset, 320L, 64L);
      MemorySegment sampler_originY = data.asSlice(sampler_originY_offset, 320L, 64L);
      MemorySegment sampler_originZ = data.asSlice(sampler_originZ_offset, 320L, 64L);
      MemorySegment sampler_mulFactor = data.asSlice(sampler_mulFactor_offset, 320L, 64L);
      int index = 0;
      int startIndex = index;

      for (int i = 0; i < 8; i++) {
         ImprovedNoise sampler = ((IInterpolatedNoiseSampler)interpolated).getInterpolationNoise().getOctaveNoise(i);
         if (sampler != null) {
            MemorySegment.copy(
               int8
                  ? MemorySegment.ofArray(((IPerlinNoiseSampler)sampler).getPermutation())
                  : MemorySegment.ofArray(MemoryUtil.byte2int(((IPerlinNoiseSampler)sampler).getPermutation())),
               0L,
               sampler_permutations,
               index * 256L * (int8 ? 1L : 4L),
               256L * (int8 ? 1L : 4L)
            );
            sampler_originX.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.xo);
            sampler_originY.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.yo);
            sampler_originZ.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.zo);
            sampler_mulFactor.set(ValueLayout.JAVA_DOUBLE, index * 8L, Math.pow(2.0, -i));
            index++;
         }
      }

      interpolated_noise_sampler$normal$sampler_permutations.set(
         (MemorySegment)data, (long)0L, (int)((int)(sampler_permutations_offset + startIndex * 256L * (int8 ? 1L : 4L)))
      );
      interpolated_noise_sampler$normal$sampler_originX.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originX_offset + startIndex * 8L)));
      interpolated_noise_sampler$normal$sampler_originY.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originY_offset + startIndex * 8L)));
      interpolated_noise_sampler$normal$sampler_originZ.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originZ_offset + startIndex * 8L)));
      interpolated_noise_sampler$normal$sampler_mulFactor.set((MemorySegment)data, (long)0L, (int)((int)(sampler_mulFactor_offset + startIndex * 8L)));
      interpolated_noise_sampler$normal$length.set((MemorySegment)data, (long)0L, (int)(index - startIndex));
      index = 8;
      startIndex = 8;

      for (int i = 0; i < 16; i++) {
         ImprovedNoise sampler = ((IInterpolatedNoiseSampler)interpolated).getLowerInterpolatedNoise().getOctaveNoise(i);
         if (sampler != null) {
            MemorySegment.copy(
               int8
                  ? MemorySegment.ofArray(((IPerlinNoiseSampler)sampler).getPermutation())
                  : MemorySegment.ofArray(MemoryUtil.byte2int(((IPerlinNoiseSampler)sampler).getPermutation())),
               0L,
               sampler_permutations,
               index * 256L * (int8 ? 1L : 4L),
               256L * (int8 ? 1L : 4L)
            );
            sampler_originX.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.xo);
            sampler_originY.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.yo);
            sampler_originZ.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.zo);
            sampler_mulFactor.set(ValueLayout.JAVA_DOUBLE, index * 8L, Math.pow(2.0, -i));
            index++;
         }
      }

      interpolated_noise_sampler$lower$sampler_permutations.set(
         (MemorySegment)data, (long)0L, (int)((int)(sampler_permutations_offset + startIndex * 256L * (int8 ? 1L : 4L)))
      );
      interpolated_noise_sampler$lower$sampler_originX.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originX_offset + startIndex * 8L)));
      interpolated_noise_sampler$lower$sampler_originY.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originY_offset + startIndex * 8L)));
      interpolated_noise_sampler$lower$sampler_originZ.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originZ_offset + startIndex * 8L)));
      interpolated_noise_sampler$lower$sampler_mulFactor.set((MemorySegment)data, (long)0L, (int)((int)(sampler_mulFactor_offset + startIndex * 8L)));
      interpolated_noise_sampler$lower$length.set((MemorySegment)data, (long)0L, (int)(index - startIndex));
      index = 24;
      startIndex = 24;

      for (int i = 0; i < 16; i++) {
         ImprovedNoise sampler = ((IInterpolatedNoiseSampler)interpolated).getUpperInterpolatedNoise().getOctaveNoise(i);
         if (sampler != null) {
            MemorySegment.copy(
               int8
                  ? MemorySegment.ofArray(((IPerlinNoiseSampler)sampler).getPermutation())
                  : MemorySegment.ofArray(MemoryUtil.byte2int(((IPerlinNoiseSampler)sampler).getPermutation())),
               0L,
               sampler_permutations,
               index * 256L * (int8 ? 1L : 4L),
               256L * (int8 ? 1L : 4L)
            );
            sampler_originX.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.xo);
            sampler_originY.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.yo);
            sampler_originZ.set(ValueLayout.JAVA_DOUBLE, index * 8L, sampler.zo);
            sampler_mulFactor.set(ValueLayout.JAVA_DOUBLE, index * 8L, Math.pow(2.0, -i));
            index++;
         }
      }

      interpolated_noise_sampler$upper$sampler_permutations.set(
         (MemorySegment)data, (long)0L, (int)((int)(sampler_permutations_offset + startIndex * 256L * (int8 ? 1L : 4L)))
      );
      interpolated_noise_sampler$upper$sampler_originX.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originX_offset + startIndex * 8L)));
      interpolated_noise_sampler$upper$sampler_originY.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originY_offset + startIndex * 8L)));
      interpolated_noise_sampler$upper$sampler_originZ.set((MemorySegment)data, (long)0L, (int)((int)(sampler_originZ_offset + startIndex * 8L)));
      interpolated_noise_sampler$upper$sampler_mulFactor.set((MemorySegment)data, (long)0L, (int)((int)(sampler_mulFactor_offset + startIndex * 8L)));
      interpolated_noise_sampler$upper$length.set((MemorySegment)data, (long)0L, (int)(index - startIndex));
      VarHandle.fullFence();
      return data;
   }

   public static MemorySegment biome_search_tree_node$branch_children$children_offset(MemorySegment segment) {
      return segment.asSlice(
         biome_search_tree_node.byteOffset(
            PathElement.groupElement("union0"), PathElement.groupElement("branch_children"), PathElement.groupElement("children_offset")
         ),
         7L * ValueLayout.JAVA_INT.byteSize()
      );
   }

   public static MemorySegment biome_search_tree_node$node_minmaxs$maxs(MemorySegment segment) {
      return segment.asSlice(
         biome_search_tree_node.byteOffset(PathElement.groupElement("union0"), PathElement.groupElement("node_minmaxs"), PathElement.groupElement("maxs")),
         7L * ValueLayout.JAVA_SHORT.byteSize()
      );
   }

   public static MemorySegment biome_search_tree_node$node_minmaxs$mins(MemorySegment segment) {
      return segment.asSlice(
         biome_search_tree_node.byteOffset(PathElement.groupElement("union0"), PathElement.groupElement("node_minmaxs"), PathElement.groupElement("mins")),
         7L * ValueLayout.JAVA_SHORT.byteSize()
      );
   }

   public static BindingsTemplate.NativeBiomeSearchTree biome_search_tree_node$create(Arena arena, RTree<Holder<Biome>> searchTree) {
      class TreeFlattener {
         private final List<TreeFlattener.SerializedTreeNode> nodes = new ArrayList<>();
         private final Object2IntLinkedOpenHashMap<Holder<Biome>> biomeIdMap = new Object2IntLinkedOpenHashMap();
         private int treeDepth;

         TreeFlattener() {
            this.biomeIdMap.defaultReturnValue(Integer.MIN_VALUE);
            this.nodes.add(new TreeFlattener.SerializedTreeNode());
         }

         public int consume(Node<Holder<Biome>> node, int depth) {
            Objects.requireNonNull(node, "node cannot be null");
            if (depth > this.treeDepth) {
               this.treeDepth = depth;
            }

            TreeFlattener.SerializedTreeNode serializedNode = new TreeFlattener.SerializedTreeNode();
            Parameter[] parameters = ((IMultiNoiseUtilSearchTreeTreeNode)node).getParameters();
            Assertions.assertTrue(parameters.length == 7);

            for (int i = 0; i < 7; i++) {
               serializedNode.maxs[i] = (short)parameters[i].max();
               serializedNode.mins[i] = (short)parameters[i].min();
               Assertions.assertTrue(serializedNode.maxs[i] == parameters[i].max(), "max value out of range: " + parameters[i].max() + " for parameter " + i);
               Assertions.assertTrue(serializedNode.mins[i] == parameters[i].min(), "min value out of range: " + parameters[i].min() + " for parameter " + i);
            }

            int index = this.nodes.size();
            this.nodes.add(serializedNode);
            if (node instanceof SubTree<Holder<Biome>> branchNode) {
               serializedNode.isBranch = true;
               TreeFlattener.SerializedTreeNode childrenOffsetNode = new TreeFlattener.SerializedTreeNode();
               childrenOffsetNode.isBranch = true;
               childrenOffsetNode.isChildrenOffsets = true;
               Arrays.fill(childrenOffsetNode.childrenOffsets, 0);
               this.nodes.add(childrenOffsetNode);
               Node<Holder<Biome>>[] subTree = ((IMultiNoiseUtilSearchTreeTreeBranchNode)branchNode).getSubTree();
               Assertions.assertTrue(subTree.length <= 7);

               for (int i = 0; i < subTree.length; i++) {
                  Node<Holder<Biome>> child = subTree[i];
                  if (child != null) {
                     childrenOffsetNode.childrenOffsets[i] = this.consume(child, depth + 1);
                  } else {
                     childrenOffsetNode.childrenOffsets[i] = 0;
                  }
               }
            } else if (node instanceof Leaf<Holder<Biome>> leafNode) {
               int biomeId = this.biomeIdMap
                  .computeIfAbsent((Holder)((IMultiNoiseUtilSearchTreeTreeLeafNode)leafNode).getValue(), var1 -> this.biomeIdMap.size());
               serializedNode.isBranch = false;
               serializedNode.biomeId = biomeId;
            }

            return index;
         }

         public void validate() {
            Iterator<TreeFlattener.SerializedTreeNode> iterator = this.nodes.iterator();
            iterator.next();

            while (iterator.hasNext()) {
               TreeFlattener.SerializedTreeNode node = iterator.next();
               if (!node.isBranch && node.isChildrenOffsets) {
                  throw new IllegalStateException("Leaf node cannot have children offsets");
               }

               if (node.isBranch) {
                  TreeFlattener.SerializedTreeNode childrenOffsetsNode = iterator.next();
                  if (!childrenOffsetsNode.isBranch || !childrenOffsetsNode.isChildrenOffsets) {
                     throw new IllegalStateException("Branch node must have children offsets in the next node");
                  }

                  if (!childrenOffsetsNode.isBranch && childrenOffsetsNode.isChildrenOffsets) {
                     throw new IllegalStateException("Leaf node cannot have children offsets");
                  }
               }
            }
         }

         static class SerializedTreeNode {
            public boolean isBranch;
            public boolean isChildrenOffsets = false;
            public int biomeId;
            public short[] maxs = new short[7];
            public short[] mins = new short[7];
            public int[] childrenOffsets = new int[7];
         }
      }

      TreeFlattener treeFlattener = new TreeFlattener();
      treeFlattener.consume(((IMultiNoiseUtilSearchTree)searchTree).getFirstNode(), 1);
      treeFlattener.validate();
      Holder<Biome>[] biomes = new Holder[treeFlattener.biomeIdMap.size()];
      ObjectBidirectionalIterator<Entry<Holder<Biome>>> iterator = treeFlattener.biomeIdMap.object2IntEntrySet().fastIterator();

      while (iterator.hasNext()) {
         Entry<Holder<Biome>> entry = (Entry<Holder<Biome>>)iterator.next();
         if (biomes[entry.getIntValue()] != null) {
            throw new IllegalStateException("Duplicate biome ID found: " + entry.getIntValue() + " for biome " + entry.getKey());
         }

         biomes[entry.getIntValue()] = (Holder<Biome>)entry.getKey();
      }

      MemorySegment segment = arena.allocate(treeFlattener.nodes.size() * biome_search_tree_node.byteSize(), 64L);
      List<TreeFlattener.SerializedTreeNode> nodes = treeFlattener.nodes;
      int i = 0;

      for (int nodesSize = nodes.size(); i < nodesSize; i++) {
         TreeFlattener.SerializedTreeNode node = nodes.get(i);
         MemorySegment slice = segment.asSlice(i * biome_search_tree_node.byteSize(), biome_search_tree_node.byteSize());
         biome_search_tree_node$state.set(
            (MemorySegment)slice, (long)0L, (int)((node.isBranch ? Integer.MIN_VALUE : 0) | (node.isChildrenOffsets ? 1073741824 : 0) | node.biomeId)
         );
         if (node.isChildrenOffsets) {
            MemorySegment childrenOffsets = biome_search_tree_node$branch_children$children_offset(slice);

            for (int j = 0; j < 7; j++) {
               childrenOffsets.set(ValueLayout.JAVA_INT, j * ValueLayout.JAVA_INT.byteSize(), node.childrenOffsets[j]);
            }
         } else {
            MemorySegment maxs = biome_search_tree_node$node_minmaxs$maxs(slice);
            MemorySegment mins = biome_search_tree_node$node_minmaxs$mins(slice);

            for (int j = 0; j < 7; j++) {
               maxs.set(ValueLayout.JAVA_SHORT, j * ValueLayout.JAVA_SHORT.byteSize(), node.maxs[j]);
               mins.set(ValueLayout.JAVA_SHORT, j * ValueLayout.JAVA_SHORT.byteSize(), node.mins[j]);
            }
         }
      }

      return new BindingsTemplate.NativeBiomeSearchTree(segment, biomes, treeFlattener.nodes.size(), treeFlattener.treeDepth);
   }

   public record NativeBiomeSearchTree(MemorySegment segment, Holder<Biome>[] biomes, int node_c, int tree_depth) {
   }
}
